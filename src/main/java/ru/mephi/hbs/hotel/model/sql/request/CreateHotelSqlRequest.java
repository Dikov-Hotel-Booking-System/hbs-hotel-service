package ru.mephi.hbs.hotel.model.sql.request;

import jakarta.annotation.Nonnull;
import lombok.Builder;

@Builder
public record CreateHotelSqlRequest(

        @Nonnull
        String name,

        @Nonnull
        String address

) {}
