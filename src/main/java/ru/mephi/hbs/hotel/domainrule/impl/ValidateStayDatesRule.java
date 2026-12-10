package ru.mephi.hbs.hotel.domainrule.impl;

import jakarta.annotation.Nonnull;
import ru.mephi.hbs.hotel.annotation.DomainRule;
import ru.mephi.hbs.hotel.domainrule.UnreturnedRule;
import ru.mephi.hbs.hotel.exception.BusinessLogicException;
import ru.mephi.hbs.hotel.model.domainrule.request.StayDatesRuleRequest;

import static ru.mephi.hbs.hotel.exception.BusinessErrorType.INVALID_STAY_DATES;

@DomainRule
public class ValidateStayDatesRule implements UnreturnedRule<StayDatesRuleRequest> {

    @Override
    public void apply(@Nonnull StayDatesRuleRequest request) {
        if (!request.startDate().isBefore(request.endDate())) {
            throw BusinessLogicException.of(INVALID_STAY_DATES);
        }
    }

}
