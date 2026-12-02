package ru.mephi.hbs.hotel.repository.impl;

import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.mephi.hbs.hotel.model.sql.request.CreateHotelSqlRequest;
import ru.mephi.hbs.hotel.model.sql.response.CreateHotelSqlResponse;
import ru.mephi.hbs.hotel.repository.CreateHotelRepository;

import java.util.Optional;

import static lombok.AccessLevel.PRIVATE;
import static ru.mephi.hbs.hotel.enums.QueryPath.CREATE_HOTEL;
import static ru.mephi.hbs.hotel.enums.QueryPath.EXISTS_HOTEL_BY_ADDRESS;

@Repository
@RequiredArgsConstructor
@FieldDefaults(level = PRIVATE, makeFinal = true)
public class CreateHotelJdbcRepository implements CreateHotelRepository {

    JdbcClient jdbcClient;

    @Override
    public boolean existsByAddress(@Nonnull String address) {
        return jdbcClient.sql(EXISTS_HOTEL_BY_ADDRESS.sql())
                .param("address", address)
                .query(Boolean.class)
                .single();
    }

    @Override
    public Optional<CreateHotelSqlResponse> createHotel(@Nonnull CreateHotelSqlRequest request) {
        return jdbcClient.sql(CREATE_HOTEL.sql())
                .param("name", request.name())
                .param("address", request.address())
                .query((rs, rowNum) -> CreateHotelSqlResponse.builder()
                        .id(rs.getLong("id"))
                        .name(rs.getString("name"))
                        .address(rs.getString("address"))
                        .build()
                )
                .optional();
    }

}
