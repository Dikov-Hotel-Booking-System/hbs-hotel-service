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
import org.springframework.core.io.support.PropertiesLoaderUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import ru.mephi.hbs.hotel.exception.BusinessErrorType;
import ru.mephi.hbs.hotel.model.api.response.ErrorApiResponse;

import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import static java.util.function.Function.identity;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@Component
public class BusinessErrorOpenApiCustomizer implements OpenApiCustomizer {

    private static final String ERROR_SCHEMA = ErrorApiResponse.class.getSimpleName();

    private final Map<String, List<BusinessErrorType>> operationErrors;

    public BusinessErrorOpenApiCustomizer(
            @Value("classpath:openapi-business-errors.properties") Resource source
    ) throws IOException {
        Properties properties = PropertiesLoaderUtils.loadProperties(source);
        operationErrors = properties.stringPropertyNames().stream()
                .collect(toMap(identity(), operationId -> Arrays.stream(properties.getProperty(operationId).split(",", -1))
                        .map(String::trim)
                        .map(BusinessErrorType::valueOf)
                        .distinct()
                        .toList()
                ));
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
