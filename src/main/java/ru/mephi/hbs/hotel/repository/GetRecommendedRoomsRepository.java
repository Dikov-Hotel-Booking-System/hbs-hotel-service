package ru.mephi.hbs.hotel.repository;

import jakarta.annotation.Nonnull;
import ru.mephi.hbs.hotel.model.sql.request.GetRecommendedRoomsSqlRequest;
import ru.mephi.hbs.hotel.model.sql.request.RecommendedRoomDatesSqlRequest;
import ru.mephi.hbs.hotel.model.sql.response.GetRecommendedRoomsSqlResponse;

import java.util.List;

public interface GetRecommendedRoomsRepository {

    List<GetRecommendedRoomsSqlResponse> getRecommendedRooms(@Nonnull GetRecommendedRoomsSqlRequest request);

    Long countRecommendedRooms(@Nonnull RecommendedRoomDatesSqlRequest dates);

}
