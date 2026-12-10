package ru.mephi.hbs.hotel.mapper.impl;

import jakarta.annotation.Nonnull;
import ru.mephi.hbs.hotel.annotation.Mapper;
import ru.mephi.hbs.hotel.mapper.ToApiMapper;
import ru.mephi.hbs.hotel.model.api.response.GetAvailableRoomsApiResponse.AvailableRoomItemApiResponse;
import ru.mephi.hbs.hotel.model.sql.response.GetAvailableRoomsSqlResponse;

@Mapper
public class AvailableRoomItemApiMapper implements ToApiMapper<GetAvailableRoomsSqlResponse, AvailableRoomItemApiResponse> {

    @Override
    public AvailableRoomItemApiResponse toApi(@Nonnull GetAvailableRoomsSqlResponse source) {
        return AvailableRoomItemApiResponse.builder()
                .id(source.id())
                .hotelId(source.hotelId())
                .number(source.number())
                .build();
    }

}
