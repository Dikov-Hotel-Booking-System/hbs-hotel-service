package ru.mephi.hbs.hotel.repository;

import jakarta.annotation.Nonnull;
import ru.mephi.hbs.hotel.model.sql.request.GetAvailableRoomsSqlRequest;
import ru.mephi.hbs.hotel.model.sql.request.RoomAvailabilityDatesSqlRequest;
import ru.mephi.hbs.hotel.model.sql.response.GetAvailableRoomsSqlResponse;

import java.util.List;

public interface GetRecommendedRoomsRepositorySlice {

    List<GetAvailableRoomsSqlResponse> getRecommendedRooms(@Nonnull GetAvailableRoomsSqlRequest request);

    Long countAvailableRooms(@Nonnull RoomAvailabilityDatesSqlRequest dates);

}
