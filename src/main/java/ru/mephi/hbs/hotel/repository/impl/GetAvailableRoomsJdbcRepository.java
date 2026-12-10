package ru.mephi.hbs.hotel.repository.impl;

import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.mephi.hbs.hotel.model.sql.request.GetAvailableRoomsSqlRequest;
import ru.mephi.hbs.hotel.model.sql.request.RoomAvailabilityDatesSqlRequest;
import ru.mephi.hbs.hotel.model.sql.response.GetAvailableRoomsSqlResponse;
import ru.mephi.hbs.hotel.repository.GetAvailableRoomsRepository;
import ru.mephi.hbs.hotel.repository.GetRecommendedRoomsRepositorySlice;

import java.util.List;

import static lombok.AccessLevel.PRIVATE;
import static ru.mephi.hbs.hotel.enums.QueryPath.COUNT_AVAILABLE_ROOMS;
import static ru.mephi.hbs.hotel.enums.QueryPath.GET_AVAILABLE_ROOMS;

@Repository
@RequiredArgsConstructor
@FieldDefaults(level = PRIVATE, makeFinal = true)
public class GetAvailableRoomsJdbcRepository implements GetAvailableRoomsRepository,
        GetRecommendedRoomsRepositorySlice {

    JdbcClient jdbcClient;

    @Override
    public List<GetAvailableRoomsSqlResponse> getAvailableRooms(@Nonnull GetAvailableRoomsSqlRequest request) {
        return queryRooms(request, false);
    }

    @Override
    public List<GetAvailableRoomsSqlResponse> getRecommendedRooms(@Nonnull GetAvailableRoomsSqlRequest request) {
        return queryRooms(request, true);
    }

    @Override
    public Long countAvailableRooms(@Nonnull RoomAvailabilityDatesSqlRequest dates) {
        return jdbcClient.sql(COUNT_AVAILABLE_ROOMS.sql())
                .param("start_date", dates.startDate())
                .param("end_date", dates.endDate())
                .query(Long.class)
                .single();
    }

    private List<GetAvailableRoomsSqlResponse> queryRooms(
            @Nonnull GetAvailableRoomsSqlRequest request,
            boolean sortByTimesBooked
    ) {
        return jdbcClient.sql(GET_AVAILABLE_ROOMS.sql())
                .param("start_date", request.dates().startDate())
                .param("end_date", request.dates().endDate())
                .param("sort_by_times_booked", sortByTimesBooked)
                .param("limit", request.limit())
                .param("offset", request.offset())
                .query((rs, rowNum) -> GetAvailableRoomsSqlResponse.builder()
                        .id(rs.getLong("id"))
                        .hotelId(rs.getLong("hotel_id"))
                        .number(rs.getString("number"))
                        .build()
                )
                .list();
    }

}
