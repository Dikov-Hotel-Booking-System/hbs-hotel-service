package ru.mephi.hbs.hotel.domainrule.impl;

import jakarta.annotation.Nonnull;
import org.springframework.stereotype.Component;
import ru.mephi.hbs.hotel.domainrule.StayDatesRule;
import ru.mephi.hbs.hotel.exception.BusinessLogicException;
import ru.mephi.hbs.hotel.model.domainrule.request.StayDatesRuleRequest;

import static ru.mephi.hbs.hotel.exception.BusinessErrorType.INVALID_STAY_DATES;

@Component
public class ValidateStayDatesRule implements StayDatesRule {

    @Override
    public void validate(@Nonnull StayDatesRuleRequest request) {
        if (!request.startDate().isBefore(request.endDate())) {
            throw BusinessLogicException.of(INVALID_STAY_DATES);
        }
    }

}
