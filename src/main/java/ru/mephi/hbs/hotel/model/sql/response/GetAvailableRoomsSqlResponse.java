package ru.mephi.hbs.hotel.model.sql.response;

import jakarta.annotation.Nonnull;
import lombok.Builder;

@Builder
public record GetAvailableRoomsSqlResponse(

        @Nonnull
        Long id,

        @Nonnull
        Long hotelId,

        @Nonnull
        String number

) {}
