package ru.mephi.hbs.hotel.config;

import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.mephi.hbs.hotel.exception.BusinessErrorType;
import ru.mephi.hbs.hotel.model.api.response.ErrorApiResponse;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static ru.mephi.hbs.hotel.controller.HotelController.BASE;
import static ru.mephi.hbs.hotel.exception.BusinessErrorType.HOTEL_ADDRESS_ALREADY_EXISTS;

@Configuration
public class OpenApiConfig {

    private static final String ALL = "/**";

    static final String V3_API_DOCS = "/v3/api-docs";
    static final String V3_API_DOCS_ALL = V3_API_DOCS + ALL;
    static final String V3_API_DOCS_YAML = V3_API_DOCS + ".yaml";

    private static final String SWAGGER_UI = "/swagger-ui";
    static final String SWAGGER_UI_HTML = SWAGGER_UI + ".html";
    static final String SWAGGER_UI_ALL = SWAGGER_UI + ALL;

    private static final String BEARER_AUTH = "bearerAuth";

    @Bean
    OpenAPI hotelOpenApi() {
        SecurityScheme securityScheme = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT");

        return new OpenAPI()
                .info(new Info().title("Сервис отелей").version("v0"))
                .addServersItem(new Server().url("/"))
                .components(new Components().addSecuritySchemes(BEARER_AUTH, securityScheme))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH));
    }

    @Bean
    OpenApiCustomizer createHotelBusinessResponses() {
        return openApi -> {
            BusinessErrorType errorType = HOTEL_ADDRESS_ALREADY_EXISTS;
            String schemaName = ErrorApiResponse.class.getSimpleName();
            ModelConverters.getInstance(true).read(ErrorApiResponse.class)
                    .forEach(openApi.getComponents()::addSchemas);

            ErrorApiResponse example = ErrorApiResponse.builder()
                    .errorCode(errorType.getCode())
                    .message(errorType.getMessage())
                    .build();
            MediaType body = new MediaType()
                    .schema(new Schema<>().$ref("#/components/schemas/" + schemaName))
                    .example(example);
            ApiResponse response = new ApiResponse()
                    .description(errorType.getMessage())
                    .content(new Content().addMediaType(APPLICATION_JSON_VALUE, body));

            openApi.getPaths().get(BASE).getPost().getResponses()
                    .addApiResponse(Integer.toString(errorType.getStatus().value()), response);
        };
    }

}
