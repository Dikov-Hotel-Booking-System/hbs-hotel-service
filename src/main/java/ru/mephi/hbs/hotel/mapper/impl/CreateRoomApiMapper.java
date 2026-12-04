package ru.mephi.hbs.hotel.mapper.impl;

import jakarta.annotation.Nonnull;
import ru.mephi.hbs.hotel.annotation.Mapper;
import ru.mephi.hbs.hotel.mapper.ToApiMapper;
import ru.mephi.hbs.hotel.model.api.response.CreateRoomApiResponse;
import ru.mephi.hbs.hotel.model.sql.response.CreateRoomSqlResponse;

@Mapper
public class CreateRoomApiMapper implements ToApiMapper<CreateRoomSqlResponse, CreateRoomApiResponse> {

    @Override
    public CreateRoomApiResponse toApi(@Nonnull CreateRoomSqlResponse source) {
        return CreateRoomApiResponse.builder()
                .id(source.id())
                .hotelId(source.hotelId())
                .number(source.number())
                .build();
    }

}
