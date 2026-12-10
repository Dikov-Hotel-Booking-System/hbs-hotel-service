package ru.mephi.hbs.hotel.model.domainrule.request;

import jakarta.annotation.Nonnull;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record StayDatesRuleRequest(

        @Nonnull
        LocalDate startDate,

        @Nonnull
        LocalDate endDate

) {}
