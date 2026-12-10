package ru.mephi.hbs.hotel.domainrule;

import jakarta.annotation.Nonnull;

import java.time.LocalDate;

public interface StayDatesRule {

    void validate(@Nonnull LocalDate startDate, @Nonnull LocalDate endDate);

}
