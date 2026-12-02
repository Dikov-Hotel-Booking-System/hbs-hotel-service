package ru.mephi.hbs.hotel.mapper.impl;

import jakarta.annotation.Nonnull;
import ru.mephi.hbs.hotel.annotation.Mapper;
import ru.mephi.hbs.hotel.mapper.ToApiMapper;
import ru.mephi.hbs.hotel.model.api.response.CreateHotelApiResponse;
import ru.mephi.hbs.hotel.model.sql.response.CreateHotelSqlResponse;

@Mapper
public class CreateHotelApiMapper implements ToApiMapper<CreateHotelSqlResponse, CreateHotelApiResponse> {

    @Override
    public CreateHotelApiResponse toApi(@Nonnull CreateHotelSqlResponse source) {
        return CreateHotelApiResponse.builder()
                .id(source.id())
                .name(source.name())
                .address(source.address())
                .build();
    }

}
