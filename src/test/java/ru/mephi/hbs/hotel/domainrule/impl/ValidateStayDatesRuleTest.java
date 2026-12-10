package ru.mephi.hbs.hotel.domainrule.impl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ru.mephi.hbs.hotel.domainrule.UnreturnedRule;
import ru.mephi.hbs.hotel.exception.BusinessLogicException;
import ru.mephi.hbs.hotel.model.domainrule.request.StayDatesRuleRequest;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static ru.mephi.hbs.hotel.exception.BusinessErrorType.INVALID_STAY_DATES;

class ValidateStayDatesRuleTest {

    private static final LocalDate START_DATE = LocalDate.of(2026, 12, 5);

    private final UnreturnedRule<StayDatesRuleRequest> stayDatesRule = new ValidateStayDatesRule();

    @Test
    @DisplayName("Правило принимает выезд на следующий день после заезда")
    void acceptsCheckoutAfterCheckin() {
        StayDatesRuleRequest request = StayDatesRuleRequest.builder()
                .startDate(START_DATE)
                .endDate(START_DATE.plusDays(1))
                .build();

        assertDoesNotThrow(() -> stayDatesRule.apply(request));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    @DisplayName("Правило отклоняет выезд в день заезда или раньше")
    void rejectsCheckoutOnOrBeforeCheckin(int checkoutOffset) {
        StayDatesRuleRequest request = StayDatesRuleRequest.builder()
                .startDate(START_DATE)
                .endDate(START_DATE.plusDays(checkoutOffset))
                .build();

        BusinessLogicException exception = assertThrows(BusinessLogicException.class,
                () -> stayDatesRule.apply(request));

        assertEquals(INVALID_STAY_DATES, exception.getErrorType());
    }

}
