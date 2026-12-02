package ru.mephi.hbs.hotel.mapper.impl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.mephi.hbs.hotel.model.api.response.CreateHotelApiResponse;
import ru.mephi.hbs.hotel.model.sql.response.CreateHotelSqlResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CreateHotelApiMapperTest {

    private static final long HOTEL_ID = 1L;
    private static final String NAME = "name";
    private static final String ADDRESS = "address";

    private final CreateHotelApiMapper mapper = new CreateHotelApiMapper();

    @Test
    @DisplayName("Данные сохранённого отеля переносятся в ответ")
    void toApi_shouldMapHotelFields() {
        CreateHotelSqlResponse source = CreateHotelSqlResponse.builder()
                .id(HOTEL_ID)
                .name(NAME)
                .address(ADDRESS)
                .build();

        CreateHotelApiResponse response = mapper.toApi(source);

        assertEquals(HOTEL_ID, response.id());
        assertEquals(NAME, response.name());
        assertEquals(ADDRESS, response.address());
    }

}
