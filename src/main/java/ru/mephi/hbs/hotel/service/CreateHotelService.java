package ru.mephi.hbs.hotel.service;

import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mephi.hbs.hotel.mapper.ToApiMapper;
import ru.mephi.hbs.hotel.model.api.request.CreateHotelApiRequest;
import ru.mephi.hbs.hotel.model.api.response.CreateHotelApiResponse;
import ru.mephi.hbs.hotel.model.sql.request.CreateHotelSqlRequest;
import ru.mephi.hbs.hotel.model.sql.response.CreateHotelSqlResponse;
import ru.mephi.hbs.hotel.repository.CreateHotelRepository;

import static lombok.AccessLevel.PRIVATE;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = PRIVATE, makeFinal = true)
public class CreateHotelService {

    CreateHotelRepository createHotelRepository;

    ToApiMapper<CreateHotelSqlResponse, CreateHotelApiResponse> createHotelApiMapper;

    @Transactional
    public CreateHotelApiResponse createHotel(@Nonnull CreateHotelApiRequest request) {
        CreateHotelSqlResponse hotel = createHotelRepository.createHotel(CreateHotelSqlRequest.builder()
                .name(request.name())
                .address(request.address())
                .build()
        );
        return createHotelApiMapper.toApi(hotel);
    }

}
