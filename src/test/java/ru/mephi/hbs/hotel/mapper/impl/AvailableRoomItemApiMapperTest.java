package ru.mephi.hbs.hotel.mapper.impl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.mephi.hbs.hotel.model.api.response.GetAvailableRoomsApiResponse.AvailableRoomItemApiResponse;
import ru.mephi.hbs.hotel.model.sql.response.GetAvailableRoomsSqlResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AvailableRoomItemApiMapperTest {

    private static final long ROOM_ID = 1L;
    private static final long HOTEL_ID = 2L;
    private static final String NUMBER = "number";

    @Test
    @DisplayName("Маппер переносит идентификаторы и обозначение номера")
    void mapsAvailableRoom() {
        AvailableRoomItemApiMapper mapper = new AvailableRoomItemApiMapper();
        GetAvailableRoomsSqlResponse source = GetAvailableRoomsSqlResponse.builder()
                .id(ROOM_ID)
                .hotelId(HOTEL_ID)
                .number(NUMBER)
                .build();

        AvailableRoomItemApiResponse response = mapper.toApi(source);

        assertEquals(ROOM_ID, response.id());
        assertEquals(HOTEL_ID, response.hotelId());
        assertEquals(NUMBER, response.number());
    }

}
