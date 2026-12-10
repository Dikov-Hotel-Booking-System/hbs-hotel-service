package ru.mephi.hbs.hotel.mapper.impl;

import jakarta.annotation.Nonnull;
import ru.mephi.hbs.hotel.annotation.Mapper;
import ru.mephi.hbs.hotel.mapper.ToApiMapper;
import ru.mephi.hbs.hotel.model.api.response.GetRoomStatisticsApiResponse.RoomStatisticsItemApiResponse;
import ru.mephi.hbs.hotel.model.sql.response.GetRoomStatisticsSqlResponse;

@Mapper
public class RoomStatisticsItemApiMapper
        implements ToApiMapper<GetRoomStatisticsSqlResponse, RoomStatisticsItemApiResponse> {

    @Override
    public RoomStatisticsItemApiResponse toApi(@Nonnull GetRoomStatisticsSqlResponse source) {
        return RoomStatisticsItemApiResponse.builder()
                .id(source.id())
                .hotelId(source.hotelId())
                .number(source.number())
                .timesBooked(source.timesBooked())
                .build();
    }

}
