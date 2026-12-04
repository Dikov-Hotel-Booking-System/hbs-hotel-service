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
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

class BusinessErrorOpenApiCustomizerTest {

    @Test
    @DisplayName("Ошибки попадают только в заданную операцию и делят один ответ при совпадении статуса")
    void customise_shouldGroupErrorsForConfiguredOperation() throws IOException {
        String markdown = """
                ## OpenAPI

                ```openapi errors=HOTEL_NOT_FOUND, ROOM_NUMBER_ALREADY_EXISTS, HOTEL_ADDRESS_ALREADY_EXISTS
                createRoom
                ```

                ```openapi
                getHotels
                ```
                """;
        Resource document = new ByteArrayResource(markdown.getBytes(UTF_8));
        BusinessErrorOpenApiCustomizer customizer = new BusinessErrorOpenApiCustomizer(new Resource[]{document});
        Operation createRoom = new Operation().operationId("createRoom")
                .responses(new ApiResponses().addApiResponse("201", new ApiResponse().description("Created")));
        Operation getHotels = new Operation().operationId("getHotels")
                .responses(new ApiResponses().addApiResponse("200", new ApiResponse().description("OK")));
        OpenAPI openApi = new OpenAPI()
                .components(new Components())
                .path("/api/rooms", new PathItem().post(createRoom))
                .path("/api/hotels", new PathItem().get(getHotels));

        customizer.customise(openApi);

        assertEquals(Set.of("201", "404", "409"), createRoom.getResponses().keySet());
        assertEquals(Set.of("200"), getHotels.getResponses().keySet());
        MediaType conflictBody = createRoom.getResponses().get("409").getContent().get(APPLICATION_JSON_VALUE);
        assertEquals(Set.of("ROOM_NUMBER_ALREADY_EXISTS", "HOTEL_ADDRESS_ALREADY_EXISTS"), conflictBody.getExamples().keySet());
    }

}
