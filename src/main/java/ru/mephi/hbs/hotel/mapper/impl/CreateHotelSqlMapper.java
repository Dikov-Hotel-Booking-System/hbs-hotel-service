package ru.mephi.hbs.hotel.mapper.impl;

import jakarta.annotation.Nonnull;
import ru.mephi.hbs.hotel.annotation.Mapper;
import ru.mephi.hbs.hotel.mapper.ToSqlMapper;
import ru.mephi.hbs.hotel.model.api.request.CreateHotelApiRequest;
import ru.mephi.hbs.hotel.model.sql.request.CreateHotelSqlRequest;

@Mapper
public class CreateHotelSqlMapper implements ToSqlMapper<CreateHotelApiRequest, CreateHotelSqlRequest> {

    @Override
    public CreateHotelSqlRequest toSql(@Nonnull CreateHotelApiRequest source) {
        return CreateHotelSqlRequest.builder()
                .name(source.name())
                .address(source.address())
                .build();
    }

}
