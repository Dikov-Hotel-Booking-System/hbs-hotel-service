package ru.mephi.hbs.hotel.service;

import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mephi.hbs.hotel.exception.BusinessLogicException;
import ru.mephi.hbs.hotel.mapper.ToApiMapper;
import ru.mephi.hbs.hotel.mapper.ToSqlMapper;
import ru.mephi.hbs.hotel.model.api.request.CreateHotelApiRequest;
import ru.mephi.hbs.hotel.model.api.response.CreateHotelApiResponse;
import ru.mephi.hbs.hotel.model.sql.request.CreateHotelSqlRequest;
import ru.mephi.hbs.hotel.model.sql.response.CreateHotelSqlResponse;
import ru.mephi.hbs.hotel.repository.CreateHotelRepository;

import static lombok.AccessLevel.PRIVATE;
import static ru.mephi.hbs.hotel.exception.ErrorType.HOTEL_ADDRESS_ALREADY_EXISTS;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = PRIVATE, makeFinal = true)
public class CreateHotelService {

    CreateHotelRepository createHotelRepository;

    ToSqlMapper<CreateHotelApiRequest, CreateHotelSqlRequest> createHotelSqlMapper;
    ToApiMapper<CreateHotelSqlResponse, CreateHotelApiResponse> createHotelApiMapper;

    @Transactional
    public CreateHotelApiResponse createHotel(@Nonnull CreateHotelApiRequest request) {
        if (createHotelRepository.existsByAddress(request.address())) {
            throw BusinessLogicException.of(HOTEL_ADDRESS_ALREADY_EXISTS);
        }

        CreateHotelSqlRequest sqlRequest = createHotelSqlMapper.toSql(request);
        CreateHotelSqlResponse hotel = createHotelRepository.createHotel(sqlRequest)
                .orElseThrow(() -> BusinessLogicException.of(HOTEL_ADDRESS_ALREADY_EXISTS));
        return createHotelApiMapper.toApi(hotel);
    }

}
