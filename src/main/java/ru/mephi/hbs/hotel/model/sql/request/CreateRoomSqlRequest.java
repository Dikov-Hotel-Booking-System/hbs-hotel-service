package ru.mephi.hbs.hotel.model.sql.request;

import jakarta.annotation.Nonnull;
import lombok.Builder;

@Builder
public record CreateRoomSqlRequest(

        @Nonnull
        Long hotelId,

        @Nonnull
        String number

) {}
