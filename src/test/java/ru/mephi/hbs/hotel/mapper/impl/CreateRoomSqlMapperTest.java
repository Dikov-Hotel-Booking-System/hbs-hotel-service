package ru.mephi.hbs.hotel.mapper.impl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.mephi.hbs.hotel.model.api.request.CreateRoomApiRequest;
import ru.mephi.hbs.hotel.model.sql.request.CreateRoomSqlRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CreateRoomSqlMapperTest {

    private static final long HOTEL_ID = 1L;
    private static final String NUMBER = "number";

    private final CreateRoomSqlMapper mapper = new CreateRoomSqlMapper();

    @Test
    @DisplayName("Маппер переносит идентификатор отеля и обозначение номера в запрос к базе")
    void toSql_shouldMapRoomFields() {
        CreateRoomApiRequest source = CreateRoomApiRequest.builder()
                .hotelId(HOTEL_ID)
                .number(NUMBER)
                .build();

        CreateRoomSqlRequest request = mapper.toSql(source);

        assertEquals(HOTEL_ID, request.hotelId());
        assertEquals(NUMBER, request.number());
    }

}
