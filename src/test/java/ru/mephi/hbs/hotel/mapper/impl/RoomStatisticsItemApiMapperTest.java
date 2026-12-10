package ru.mephi.hbs.hotel.mapper.impl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.mephi.hbs.hotel.model.api.response.GetRoomStatisticsApiResponse.RoomStatisticsItemApiResponse;
import ru.mephi.hbs.hotel.model.sql.response.GetRoomStatisticsSqlResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RoomStatisticsItemApiMapperTest {

    private static final long ROOM_ID = 1L;
    private static final long HOTEL_ID = 2L;
    private static final String NUMBER = "number";
    private static final int TIMES_BOOKED = 3;

    @Test
    @DisplayName("Маппер переносит номер, его отель и число бронирований в ответ")
    void mapsRoomStatistics() {
        RoomStatisticsItemApiMapper mapper = new RoomStatisticsItemApiMapper();
        GetRoomStatisticsSqlResponse source = GetRoomStatisticsSqlResponse.builder()
                .id(ROOM_ID)
                .hotelId(HOTEL_ID)
                .number(NUMBER)
                .timesBooked(TIMES_BOOKED)
                .build();

        RoomStatisticsItemApiResponse response = mapper.toApi(source);

        assertEquals(ROOM_ID, response.id());
        assertEquals(HOTEL_ID, response.hotelId());
        assertEquals(NUMBER, response.number());
        assertEquals(TIMES_BOOKED, response.timesBooked());
    }

}
