package ru.mephi.hbs.hotel.mapper.impl;

import jakarta.annotation.Nonnull;
import ru.mephi.hbs.hotel.annotation.Mapper;
import ru.mephi.hbs.hotel.mapper.ToApiMapper;
import ru.mephi.hbs.hotel.model.api.response.GetRecommendedRoomsApiResponse.RecommendedRoomItemApiResponse;
import ru.mephi.hbs.hotel.model.sql.response.GetRecommendedRoomsSqlResponse;

@Mapper
public class RecommendedRoomItemApiMapper implements ToApiMapper<GetRecommendedRoomsSqlResponse, RecommendedRoomItemApiResponse> {

    @Override
    public RecommendedRoomItemApiResponse toApi(@Nonnull GetRecommendedRoomsSqlResponse source) {
        return RecommendedRoomItemApiResponse.builder()
                .id(source.id())
                .hotelId(source.hotelId())
                .number(source.number())
                .build();
    }

}
