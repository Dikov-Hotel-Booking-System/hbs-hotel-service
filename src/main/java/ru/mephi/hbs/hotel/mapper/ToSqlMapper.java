package ru.mephi.hbs.hotel.mapper;

import jakarta.annotation.Nonnull;

public interface ToSqlMapper<S, T> {

    T toSql(@Nonnull S source);
}
