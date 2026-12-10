package ru.mephi.hbs.hotel.repository.impl;

import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.mephi.hbs.hotel.repository.DeleteRoomRepository;

import static lombok.AccessLevel.PRIVATE;
import static ru.mephi.hbs.hotel.enums.QueryPath.DELETE_ROOM;
import static ru.mephi.hbs.hotel.enums.QueryPath.LOCK_ROOM_FOR_DELETE;

@Repository
@RequiredArgsConstructor
@FieldDefaults(level = PRIVATE, makeFinal = true)
public class DeleteRoomJdbcRepository implements DeleteRoomRepository {

    JdbcClient jdbcClient;

    @Override
    public boolean lockRoom(long id) {
        return jdbcClient.sql(LOCK_ROOM_FOR_DELETE.sql())
                .param("id", id)
                .query(Long.class)
                .optional()
                .isPresent();
    }

    @Override
    public boolean deleteRoom(long id) {
        return jdbcClient.sql(DELETE_ROOM.sql())
                .param("id", id)
                .update() > 0;
    }

}
