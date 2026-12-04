package ru.mephi.hbs.hotel.repository.impl;

import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.mephi.hbs.hotel.model.sql.request.CreateRoomSqlRequest;
import ru.mephi.hbs.hotel.model.sql.response.CreateRoomSqlResponse;
import ru.mephi.hbs.hotel.repository.CreateRoomRepository;

import java.util.Optional;

import static lombok.AccessLevel.PRIVATE;
import static ru.mephi.hbs.hotel.enums.QueryPath.CREATE_ROOM;
import static ru.mephi.hbs.hotel.enums.QueryPath.LOCK_HOTEL;

@Repository
@RequiredArgsConstructor
@FieldDefaults(level = PRIVATE, makeFinal = true)
public class CreateRoomJdbcRepository implements CreateRoomRepository {

    JdbcClient jdbcClient;

    @Override
    public boolean lockHotel(long hotelId) {
        return jdbcClient.sql(LOCK_HOTEL.sql())
                .param("hotel_id", hotelId)
                .query(Boolean.class)
                .single();
    }

    @Override
    public Optional<CreateRoomSqlResponse> createRoom(@Nonnull CreateRoomSqlRequest request) {
        return jdbcClient.sql(CREATE_ROOM.sql())
                .param("hotel_id", request.hotelId())
                .param("number", request.number())
                .query((rs, rowNum) -> CreateRoomSqlResponse.builder()
                        .id(rs.getLong("id"))
                        .hotelId(rs.getLong("hotel_id"))
                        .number(rs.getString("number"))
                        .build()
                )
                .optional();
    }

}
