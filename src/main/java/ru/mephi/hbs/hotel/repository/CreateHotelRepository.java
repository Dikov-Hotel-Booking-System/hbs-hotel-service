package ru.mephi.hbs.hotel.repository;

import jakarta.annotation.Nonnull;
import ru.mephi.hbs.hotel.model.sql.request.CreateHotelSqlRequest;
import ru.mephi.hbs.hotel.model.sql.response.CreateHotelSqlResponse;

public interface CreateHotelRepository {

    CreateHotelSqlResponse createHotel(@Nonnull CreateHotelSqlRequest request);

}
