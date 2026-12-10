package ru.mephi.hbs.hotel.model.sql.request;

import jakarta.annotation.Nonnull;
import lombok.Builder;

@Builder
public record GetAvailableRoomsSqlRequest(

        @Nonnull
        RoomAvailabilityDatesSqlRequest dates,

        @Nonnull
        Integer limit,

        @Nonnull
        Long offset

) {}
