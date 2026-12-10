package ru.mephi.hbs.hotel.repository.impl;

import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.mephi.hbs.hotel.repository.DeleteHotelRepository;

import static lombok.AccessLevel.PRIVATE;
import static ru.mephi.hbs.hotel.enums.QueryPath.DELETE_HOTEL;
import static ru.mephi.hbs.hotel.enums.QueryPath.LOCK_HOTEL_FOR_DELETE;

@Repository
@RequiredArgsConstructor
@FieldDefaults(level = PRIVATE, makeFinal = true)
public class DeleteHotelJdbcRepository implements DeleteHotelRepository {

    JdbcClient jdbcClient;

    @Override
    public boolean lockHotel(long id) {
        return jdbcClient.sql(LOCK_HOTEL_FOR_DELETE.sql())
                .param("id", id)
                .query(Long.class)
                .optional()
                .isPresent();
    }

    @Override
    public boolean deleteHotel(long id) {
        return jdbcClient.sql(DELETE_HOTEL.sql())
                .param("id", id)
                .update() > 0;
    }

}
