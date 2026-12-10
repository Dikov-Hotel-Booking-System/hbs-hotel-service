package ru.mephi.hbs.hotel.model.sql.request;

import lombok.Builder;

import java.time.LocalDate;

@Builder
public record ReleaseRoomSqlRequest(

        long roomId,
        long bookingId,
        LocalDate startDate,
        LocalDate endDate

) {}
