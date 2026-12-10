package ru.mephi.hbs.hotel.model.sql.request;

import jakarta.annotation.Nonnull;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record RoomAvailabilityDatesSqlRequest(

        @Nonnull
        LocalDate startDate,

        @Nonnull
        LocalDate endDate

) {}
