package ru.mephi.hbs.hotel.repository.impl;

import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.mephi.hbs.hotel.model.sql.request.GetRoomStatisticsSqlRequest;
import ru.mephi.hbs.hotel.model.sql.response.GetRoomStatisticsSqlResponse;
import ru.mephi.hbs.hotel.repository.GetRoomStatisticsRepository;

import java.util.List;

import static lombok.AccessLevel.PRIVATE;
import static ru.mephi.hbs.hotel.enums.QueryPath.COUNT_ROOMS;
import static ru.mephi.hbs.hotel.enums.QueryPath.GET_ROOM_STATISTICS;

@Repository
@RequiredArgsConstructor
@FieldDefaults(level = PRIVATE, makeFinal = true)
public class GetRoomStatisticsJdbcRepository implements GetRoomStatisticsRepository {

    JdbcClient jdbcClient;

    @Override
    public List<GetRoomStatisticsSqlResponse> getRoomStatistics(@Nonnull GetRoomStatisticsSqlRequest request) {
        return jdbcClient.sql(GET_ROOM_STATISTICS.sql())
                .param("limit", request.limit())
                .param("offset", request.offset())
                .query((rs, rowNum) -> GetRoomStatisticsSqlResponse.builder()
                        .id(rs.getLong("id"))
                        .hotelId(rs.getLong("hotel_id"))
                        .number(rs.getString("number"))
                        .timesBooked(rs.getInt("times_booked"))
                        .build()
                )
                .list();
    }

    @Override
    public Long countRooms() {
        return jdbcClient.sql(COUNT_ROOMS.sql())
                .query(Long.class)
                .single();
    }

}
