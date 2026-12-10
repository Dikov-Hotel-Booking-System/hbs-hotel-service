package ru.mephi.hbs.hotel.repository.impl;

import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.mephi.hbs.hotel.model.sql.request.GetRecommendedRoomsSqlRequest;
import ru.mephi.hbs.hotel.model.sql.request.RecommendedRoomDatesSqlRequest;
import ru.mephi.hbs.hotel.model.sql.response.GetRecommendedRoomsSqlResponse;
import ru.mephi.hbs.hotel.repository.GetRecommendedRoomsRepository;

import java.util.List;

import static lombok.AccessLevel.PRIVATE;
import static ru.mephi.hbs.hotel.enums.QueryPath.COUNT_RECOMMENDED_ROOMS;
import static ru.mephi.hbs.hotel.enums.QueryPath.GET_RECOMMENDED_ROOMS;

@Repository
@RequiredArgsConstructor
@FieldDefaults(level = PRIVATE, makeFinal = true)
public class GetRecommendedRoomsJdbcRepository implements GetRecommendedRoomsRepository {

    JdbcClient jdbcClient;

    @Override
    public List<GetRecommendedRoomsSqlResponse> getRecommendedRooms(@Nonnull GetRecommendedRoomsSqlRequest request) {
        return jdbcClient.sql(GET_RECOMMENDED_ROOMS.sql())
                .param("start_date", request.dates().startDate())
                .param("end_date", request.dates().endDate())
                .param("limit", request.limit())
                .param("offset", request.offset())
                .query((rs, rowNum) -> GetRecommendedRoomsSqlResponse.builder()
                        .id(rs.getLong("id"))
                        .hotelId(rs.getLong("hotel_id"))
                        .number(rs.getString("number"))
                        .build()
                )
                .list();
    }

    @Override
    public Long countRecommendedRooms(@Nonnull RecommendedRoomDatesSqlRequest dates) {
        return jdbcClient.sql(COUNT_RECOMMENDED_ROOMS.sql())
                .param("start_date", dates.startDate())
                .param("end_date", dates.endDate())
                .query(Long.class)
                .single();
    }

}
