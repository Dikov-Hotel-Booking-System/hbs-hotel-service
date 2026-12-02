package ru.mephi.hbs.hotel.repository;

import jakarta.annotation.Nonnull;
import ru.mephi.hbs.hotel.model.sql.request.CreateHotelSqlRequest;
import ru.mephi.hbs.hotel.model.sql.response.CreateHotelSqlResponse;

import java.util.Optional;

public interface CreateHotelRepository {

    boolean existsByAddress(@Nonnull String address);

    Optional<CreateHotelSqlResponse> createHotel(@Nonnull CreateHotelSqlRequest request);

}
