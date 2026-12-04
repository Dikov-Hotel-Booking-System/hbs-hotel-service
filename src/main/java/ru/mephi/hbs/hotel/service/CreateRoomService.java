package ru.mephi.hbs.hotel.service;

import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mephi.hbs.hotel.exception.BusinessLogicException;
import ru.mephi.hbs.hotel.mapper.ToApiMapper;
import ru.mephi.hbs.hotel.mapper.ToSqlMapper;
import ru.mephi.hbs.hotel.model.api.request.CreateRoomApiRequest;
import ru.mephi.hbs.hotel.model.api.response.CreateRoomApiResponse;
import ru.mephi.hbs.hotel.model.sql.request.CreateRoomSqlRequest;
import ru.mephi.hbs.hotel.model.sql.response.CreateRoomSqlResponse;
import ru.mephi.hbs.hotel.repository.CreateRoomRepository;

import static lombok.AccessLevel.PRIVATE;
import static ru.mephi.hbs.hotel.exception.BusinessErrorType.HOTEL_NOT_FOUND;
import static ru.mephi.hbs.hotel.exception.BusinessErrorType.ROOM_NUMBER_ALREADY_EXISTS;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = PRIVATE, makeFinal = true)
public class CreateRoomService {

    CreateRoomRepository createRoomRepository;

    ToSqlMapper<CreateRoomApiRequest, CreateRoomSqlRequest> createRoomSqlMapper;
    ToApiMapper<CreateRoomSqlResponse, CreateRoomApiResponse> createRoomApiMapper;

    @Transactional
    public CreateRoomApiResponse createRoom(@Nonnull CreateRoomApiRequest request) {
        if (!createRoomRepository.lockHotel(request.hotelId())) {
            throw BusinessLogicException.of(HOTEL_NOT_FOUND);
        }

        CreateRoomSqlRequest sqlRequest = createRoomSqlMapper.toSql(request);
        CreateRoomSqlResponse room = createRoomRepository.createRoom(sqlRequest)
                .orElseThrow(() -> BusinessLogicException.of(ROOM_NUMBER_ALREADY_EXISTS));

        return createRoomApiMapper.toApi(room);
    }

}
