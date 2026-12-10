package ru.mephi.hbs.hotel.domainrule;

import jakarta.annotation.Nonnull;

public interface UnreturnedRule<I> {

    void apply(@Nonnull I input);

}
