package ru.mephi.hbs.hotel.model.api.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record ReleaseRoomApiRequest(

        @NotNull
        @Positive
        @JsonProperty("booking_id")
        Long bookingId,

        @NotNull
        @JsonProperty("start_date")
        LocalDate startDate,

        @NotNull
        @JsonProperty("end_date")
        LocalDate endDate

) {}
