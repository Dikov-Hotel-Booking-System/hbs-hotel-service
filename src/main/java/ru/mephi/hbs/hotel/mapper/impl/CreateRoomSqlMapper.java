package ru.mephi.hbs.hotel.mapper.impl;

import jakarta.annotation.Nonnull;
import ru.mephi.hbs.hotel.annotation.Mapper;
import ru.mephi.hbs.hotel.mapper.ToSqlMapper;
import ru.mephi.hbs.hotel.model.api.request.CreateRoomApiRequest;
import ru.mephi.hbs.hotel.model.sql.request.CreateRoomSqlRequest;

@Mapper
public class CreateRoomSqlMapper implements ToSqlMapper<CreateRoomApiRequest, CreateRoomSqlRequest> {

    @Override
    public CreateRoomSqlRequest toSql(@Nonnull CreateRoomApiRequest source) {
        return CreateRoomSqlRequest.builder()
                .hotelId(source.hotelId())
                .number(source.number())
                .build();
    }

}
