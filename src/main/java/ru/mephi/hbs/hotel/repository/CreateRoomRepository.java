package ru.mephi.hbs.hotel.repository;

import jakarta.annotation.Nonnull;
import ru.mephi.hbs.hotel.model.sql.request.CreateRoomSqlRequest;
import ru.mephi.hbs.hotel.model.sql.response.CreateRoomSqlResponse;

import java.util.Optional;

public interface CreateRoomRepository {

    boolean lockHotel(long hotelId);

    Optional<CreateRoomSqlResponse> createRoom(@Nonnull CreateRoomSqlRequest request);

}
