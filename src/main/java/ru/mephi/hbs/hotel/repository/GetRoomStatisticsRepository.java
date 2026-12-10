package ru.mephi.hbs.hotel.repository;

import jakarta.annotation.Nonnull;
import ru.mephi.hbs.hotel.model.sql.request.GetRoomStatisticsSqlRequest;
import ru.mephi.hbs.hotel.model.sql.response.GetRoomStatisticsSqlResponse;

import java.util.List;

public interface GetRoomStatisticsRepository {

    List<GetRoomStatisticsSqlResponse> getRoomStatistics(@Nonnull GetRoomStatisticsSqlRequest request);

    Long countRooms();

}
