package ru.mephi.hbs.hotel.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.util.Set;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

class OpenApiResponsesCustomizerTest {

    @Test
    @DisplayName("Операция получает указанный успешный статус и примеры бизнес-ошибок")
    void customise_shouldUseDocumentedResponses() throws IOException {
        String markdown = """
                ## OpenAPI

                ```openapi status=201 errors=HOTEL_NOT_FOUND, ROOM_NUMBER_ALREADY_EXISTS, HOTEL_ADDRESS_ALREADY_EXISTS
                createRoom
                ```

                ```openapi
                getHotels
                ```
                """;
        Resource document = new ByteArrayResource(markdown.getBytes(UTF_8));
        OpenApiResponsesCustomizer customizer = new OpenApiResponsesCustomizer(new Resource[]{document});
        ApiResponse success = new ApiResponse().description("OK");
        Operation createRoom = new Operation().operationId("createRoom")
                .responses(new ApiResponses().addApiResponse("200", success));
        Operation getHotels = new Operation().operationId("getHotels")
                .responses(new ApiResponses().addApiResponse("200", new ApiResponse().description("OK")));
        OpenAPI openApi = new OpenAPI()
                .components(new Components())
                .path("/api/rooms", new PathItem().post(createRoom))
                .path("/api/hotels", new PathItem().get(getHotels));

        customizer.customise(openApi);

        assertEquals(Set.of("201", "404", "409"), createRoom.getResponses().keySet());
        assertSame(success, createRoom.getResponses().get("201"));
        assertEquals("Created", success.getDescription());
        assertEquals(Set.of("200"), getHotels.getResponses().keySet());
        MediaType conflictBody = createRoom.getResponses().get("409").getContent().get(APPLICATION_JSON_VALUE);
        assertEquals(Set.of("ROOM_NUMBER_ALREADY_EXISTS", "HOTEL_ADDRESS_ALREADY_EXISTS"), conflictBody.getExamples().keySet());
    }

}
