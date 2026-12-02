package ru.mephi.hbs.hotel.mapper.impl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.mephi.hbs.hotel.model.api.response.CreateRoomApiResponse;
import ru.mephi.hbs.hotel.model.sql.response.CreateRoomSqlResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CreateRoomApiMapperTest {

    private static final long ROOM_ID = 1L;
    private static final long HOTEL_ID = 2L;
    private static final String NUMBER = "number";

    private final CreateRoomApiMapper mapper = new CreateRoomApiMapper();

    @Test
    @DisplayName("Маппер переносит поля сохранённого номера в ответ")
    void toApi_shouldMapRoomFields() {
        CreateRoomSqlResponse source = CreateRoomSqlResponse.builder()
                .id(ROOM_ID)
                .hotelId(HOTEL_ID)
                .number(NUMBER)
                .build();

        CreateRoomApiResponse response = mapper.toApi(source);

        assertEquals(ROOM_ID, response.id());
        assertEquals(HOTEL_ID, response.hotelId());
        assertEquals(NUMBER, response.number());
    }

}
