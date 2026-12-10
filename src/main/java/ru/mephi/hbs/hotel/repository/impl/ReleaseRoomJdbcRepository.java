package ru.mephi.hbs.hotel.repository.impl;

import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.mephi.hbs.hotel.model.sql.request.ReleaseRoomSqlRequest;
import ru.mephi.hbs.hotel.repository.ReleaseRoomRepository;

import static lombok.AccessLevel.PRIVATE;
import static ru.mephi.hbs.hotel.enums.QueryPath.RELEASE_ROOM;

@Repository
@RequiredArgsConstructor
@FieldDefaults(level = PRIVATE, makeFinal = true)
public class ReleaseRoomJdbcRepository implements ReleaseRoomRepository {

    JdbcClient jdbcClient;

    @Override
    public void releaseRoom(@Nonnull ReleaseRoomSqlRequest request) {
        jdbcClient.sql(RELEASE_ROOM.sql())
                .param("room_id", request.roomId())
                .param("booking_id", request.bookingId())
                .param("start_date", request.startDate())
                .param("end_date", request.endDate())
                .update();
    }

}
