package ru.mephi.hbs.hotel.config;

import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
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
import static org.springframework.http.HttpStatus.OK;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@Component
public class OpenApiResponsesCustomizer implements OpenApiCustomizer {

    private static final String ERROR_SCHEMA = ErrorApiResponse.class.getSimpleName();
    private static final Pattern OPEN_API_BLOCK = Pattern.compile(
            "^```openapi(?:\\h+status=(\\d{3}))?(?:\\h+errors=([^\\r\\n]*))?\\h*\\R([^\\r\\n]+)\\R```\\h*$",
            MULTILINE
    );

    private final Map<String, DocumentedResponses> documentedResponses;

    public OpenApiResponsesCustomizer(
            @Value("classpath*:openapi/endpoints/**/*.md") Resource[] documents
    ) throws IOException {
        Map<String, DocumentedResponses> responsesByOperation = new LinkedHashMap<>();
        for (Resource document : documents) {
            Matcher block = OPEN_API_BLOCK.matcher(document.getContentAsString(UTF_8));
            while (block.find()) {
                String status = block.group(1);
                String errors = block.group(2);
                if (status == null && errors == null) {
                    continue;
                }

                String operationId = block.group(3).strip();
                DocumentedResponses responses = new DocumentedResponses(parseStatus(status), parseErrors(errors));
                if (responsesByOperation.putIfAbsent(operationId, responses) != null) {
                    throw new IllegalStateException("повторное объявление ответов OpenAPI: " + operationId);
                }
            }
        }
        documentedResponses = Map.copyOf(responsesByOperation);
    }

    @Override
    public void customise(@NonNull OpenAPI openApi) {
        Map<String, Operation> operations = openApi.getPaths().values().stream()
                .flatMap(path -> path.readOperations().stream())
                .collect(toMap(Operation::getOperationId, identity()));
        ModelConverters.getInstance(true).read(ErrorApiResponse.class)
                .forEach(openApi.getComponents()::addSchemas);

        documentedResponses.forEach((operationId, responses) -> {
            Operation operation = operations.get(operationId);
            if (operation == null) {
                throw new IllegalStateException("неизвестная операция OpenAPI: " + operationId);
            }

            HttpStatus status = responses.status();
            if (status != null) {
                setSuccessResponse(operation, status);
            }

            Map<HttpStatus, List<BusinessErrorType>> errorsByStatus = responses.errors().stream()
                    .collect(groupingBy(BusinessErrorType::getStatus, LinkedHashMap::new, toList()));
            errorsByStatus.forEach((errorStatus, statusErrors) -> operation.getResponses()
                    .addApiResponse(Integer.toString(errorStatus.value()), buildResponse(errorStatus, statusErrors))
            );
        });
    }

    private static @Nullable HttpStatus parseStatus(@Nullable String value) {
        if (value == null) {
            return null;
        }

        HttpStatus status = HttpStatus.valueOf(Integer.parseInt(value));
        if (!status.is2xxSuccessful()) {
            throw new IllegalArgumentException("ожидался успешный статус OpenAPI: " + value);
        }
        return status;
    }

    private static List<BusinessErrorType> parseErrors(@Nullable String value) {
        if (value == null) {
            return List.of();
        }
        return Arrays.stream(value.split(",", -1))
                .map(String::strip)
                .map(BusinessErrorType::valueOf)
                .distinct()
                .toList();
    }

    private static void setSuccessResponse(Operation operation, HttpStatus status) {
        ApiResponses responses = operation.getResponses();
        String code = Integer.toString(status.value());
        if (responses.containsKey(code)) {
            return;
        }

        ApiResponse response = responses.remove(Integer.toString(OK.value()));
        if (response == null) {
            throw new IllegalStateException("нет успешного ответа OpenAPI: " + operation.getOperationId());
        }
        responses.addApiResponse(code, response.description(status.getReasonPhrase()));
    }

    private static ApiResponse buildResponse(
            @NonNull HttpStatus status,
            @NonNull List<BusinessErrorType> errors
    ) {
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

    private static ErrorApiResponse buildExample(@NonNull BusinessErrorType error) {
        return ErrorApiResponse.builder()
                .errorCode(error.getCode())
                .message(error.getMessage())
                .build();
    }

    private record DocumentedResponses(@Nullable HttpStatus status, List<BusinessErrorType> errors) {}

}
