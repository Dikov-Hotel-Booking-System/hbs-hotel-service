package ru.mephi.hbs.hotel.domainrule;

import jakarta.annotation.Nonnull;
import ru.mephi.hbs.hotel.model.domainrule.request.StayDatesRuleRequest;

public interface StayDatesRule {

    void validate(@Nonnull StayDatesRuleRequest request);

}
