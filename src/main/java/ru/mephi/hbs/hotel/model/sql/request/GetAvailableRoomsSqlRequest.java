package ru.mephi.hbs.hotel.model.sql.request;

import jakarta.annotation.Nonnull;
import lombok.Builder;

@Builder
public record GetAvailableRoomsSqlRequest(

        @Nonnull
        RoomAvailabilityDatesSqlRequest dates,

        boolean sortByTimesBooked,

        @Nonnull
        Integer limit,

        @Nonnull
        Long offset

) {}
