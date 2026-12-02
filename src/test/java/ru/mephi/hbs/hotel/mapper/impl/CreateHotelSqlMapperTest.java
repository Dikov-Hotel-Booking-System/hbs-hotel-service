package ru.mephi.hbs.hotel.mapper.impl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.mephi.hbs.hotel.model.api.request.CreateHotelApiRequest;
import ru.mephi.hbs.hotel.model.sql.request.CreateHotelSqlRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CreateHotelSqlMapperTest {

    private static final String NAME = "name";
    private static final String ADDRESS = "address";

    private final CreateHotelSqlMapper mapper = new CreateHotelSqlMapper();

    @Test
    @DisplayName("Название и адрес отеля переносятся в запрос к базе")
    void toSql_shouldMapHotelFields() {
        CreateHotelApiRequest source = CreateHotelApiRequest.builder()
                .name(NAME)
                .address(ADDRESS)
                .build();

        CreateHotelSqlRequest request = mapper.toSql(source);

        assertEquals(NAME, request.name());
        assertEquals(ADDRESS, request.address());
    }

}
