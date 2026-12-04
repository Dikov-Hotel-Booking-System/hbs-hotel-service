package ru.mephi.hbs.hotel.config;

import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import ru.mephi.hbs.hotel.exception.BusinessErrorType;
import ru.mephi.hbs.hotel.model.api.response.ErrorApiResponse;

import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.util.function.Function.identity;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;
import static java.util.regex.Pattern.MULTILINE;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@Component
public class BusinessErrorOpenApiCustomizer implements OpenApiCustomizer {

    private static final String ERROR_SCHEMA = ErrorApiResponse.class.getSimpleName();
    private static final Pattern OPEN_API_ERRORS = Pattern.compile(
            "^```openapi\\h+errors=([^\\r\\n]*)\\R([^\\r\\n]+)\\R```\\h*$",
            MULTILINE
    );

    private final Map<String, List<BusinessErrorType>> operationErrors;

    public BusinessErrorOpenApiCustomizer(
            @Value("classpath*:openapi/endpoints/**/*.md") Resource[] documents
    ) throws IOException {
        Map<String, List<BusinessErrorType>> errorsByOperation = new LinkedHashMap<>();
        for (Resource document : documents) {
            Matcher block = OPEN_API_ERRORS.matcher(document.getContentAsString(UTF_8));
            while (block.find()) {
                String operationId = block.group(2).strip();
                List<BusinessErrorType> errors = Arrays.stream(block.group(1).split(",", -1))
                        .map(String::strip)
                        .map(BusinessErrorType::valueOf)
                        .distinct()
                        .toList();
                if (errorsByOperation.putIfAbsent(operationId, errors) != null) {
                    throw new IllegalStateException("повторное объявление ошибок OpenAPI: " + operationId);
                }
            }
        }
        operationErrors = Map.copyOf(errorsByOperation);
    }

    @Override
    public void customise(OpenAPI openApi) {
        Map<String, Operation> operations = openApi.getPaths().values().stream()
                .flatMap(path -> path.readOperations().stream())
                .collect(toMap(Operation::getOperationId, identity()));
        ModelConverters.getInstance(true).read(ErrorApiResponse.class)
                .forEach(openApi.getComponents()::addSchemas);

        operationErrors.forEach((operationId, errors) -> {
            Operation operation = operations.get(operationId);
            if (operation == null) {
                throw new IllegalStateException("неизвестная операция OpenAPI: " + operationId);
            }

            Map<HttpStatus, List<BusinessErrorType>> errorsByStatus = errors.stream()
                    .collect(groupingBy(BusinessErrorType::getStatus, LinkedHashMap::new, toList()));
            errorsByStatus.forEach((status, statusErrors) -> operation.getResponses()
                    .addApiResponse(Integer.toString(status.value()), buildResponse(status, statusErrors))
            );
        });
    }

    private static ApiResponse buildResponse(HttpStatus status, List<BusinessErrorType> errors) {
        MediaType body = new MediaType().schema(new Schema<>().$ref("#/components/schemas/" + ERROR_SCHEMA));
        String description = status.getReasonPhrase();
        if (errors.size() == 1) {
            BusinessErrorType error = errors.getFirst();
            description = error.getMessage();
            body.example(buildExample(error));
        } else {
            errors.forEach(error -> body.addExamples(error.name(), new Example()
                    .summary(error.getMessage())
                    .value(buildExample(error))
            ));
        }
        return new ApiResponse()
                .description(description)
                .content(new Content().addMediaType(APPLICATION_JSON_VALUE, body));
    }

    private static ErrorApiResponse buildExample(BusinessErrorType error) {
        return ErrorApiResponse.builder()
                .errorCode(error.getCode())
                .message(error.getMessage())
                .build();
    }

}
