package ru.mephi.hbs.hotel.model.sql.request;

import jakarta.annotation.Nonnull;
import lombok.Builder;

@Builder
public record GetRecommendedRoomsSqlRequest(

        @Nonnull
        RecommendedRoomDatesSqlRequest dates,

        @Nonnull
        Integer limit,

        @Nonnull
        Long offset

) {}
