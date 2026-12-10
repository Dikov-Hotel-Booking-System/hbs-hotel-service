package ru.mephi.hbs.hotel.model.api.request;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReleaseRoomApiRequestTest {

    private static final ValidatorFactory VALIDATOR_FACTORY = Validation.buildDefaultValidatorFactory();
    private static final Validator VALIDATOR = VALIDATOR_FACTORY.getValidator();
    private static final long BOOKING_ID = 1L;
    private static final String START_DATE = "2026-12-21";
    private static final String END_DATE = "2026-12-22";

    @AfterAll
    static void closeValidatorFactory() {
        VALIDATOR_FACTORY.close();
    }

    @ParameterizedTest
    @CsvSource({
            ", " + START_DATE + ", " + END_DATE + ", bookingId",
            "0, " + START_DATE + ", " + END_DATE + ", bookingId",
            "-1, " + START_DATE + ", " + END_DATE + ", bookingId",
            BOOKING_ID + ", , " + END_DATE + ", startDate",
            BOOKING_ID + ", " + START_DATE + ", , endDate",
    })
    void rejectsInvalidFields(Long bookingId, LocalDate startDate, LocalDate endDate, String field) {
        ReleaseRoomApiRequest request = ReleaseRoomApiRequest.builder()
                .bookingId(bookingId)
                .startDate(startDate)
                .endDate(endDate)
                .build();

        Set<ConstraintViolation<ReleaseRoomApiRequest>> violations = VALIDATOR.validate(request);

        assertEquals(1, violations.size());
        assertEquals(field, violations.iterator().next().getPropertyPath().toString());
    }

    @Test
    void acceptsPositiveBookingIdAndBothDates() {
        ReleaseRoomApiRequest request = ReleaseRoomApiRequest.builder()
                .bookingId(BOOKING_ID)
                .startDate(LocalDate.parse(START_DATE))
                .endDate(LocalDate.parse(END_DATE))
                .build();

        assertTrue(VALIDATOR.validate(request).isEmpty());
    }

}
