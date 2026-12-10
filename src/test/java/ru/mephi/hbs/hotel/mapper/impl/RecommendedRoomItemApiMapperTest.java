package ru.mephi.hbs.hotel.mapper.impl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.mephi.hbs.hotel.model.api.response.GetRecommendedRoomsApiResponse.RecommendedRoomItemApiResponse;
import ru.mephi.hbs.hotel.model.sql.response.GetRecommendedRoomsSqlResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RecommendedRoomItemApiMapperTest {

    private static final long ROOM_ID = 1L;
    private static final long HOTEL_ID = 2L;
    private static final String NUMBER = "number";

    @Test
    @DisplayName("Маппер переносит идентификаторы и обозначение номера")
    void mapsRecommendedRoom() {
        RecommendedRoomItemApiMapper mapper = new RecommendedRoomItemApiMapper();
        GetRecommendedRoomsSqlResponse source = GetRecommendedRoomsSqlResponse.builder()
                .id(ROOM_ID)
                .hotelId(HOTEL_ID)
                .number(NUMBER)
                .build();

        RecommendedRoomItemApiResponse response = mapper.toApi(source);

        assertEquals(ROOM_ID, response.id());
        assertEquals(HOTEL_ID, response.hotelId());
        assertEquals(NUMBER, response.number());
    }

}
