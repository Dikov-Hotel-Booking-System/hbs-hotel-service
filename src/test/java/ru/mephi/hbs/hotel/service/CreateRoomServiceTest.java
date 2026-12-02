package ru.mephi.hbs.hotel.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.mephi.hbs.hotel.exception.BusinessLogicException;
import ru.mephi.hbs.hotel.mapper.ToApiMapper;
import ru.mephi.hbs.hotel.mapper.ToSqlMapper;
import ru.mephi.hbs.hotel.model.api.request.CreateRoomApiRequest;
import ru.mephi.hbs.hotel.model.api.response.CreateRoomApiResponse;
import ru.mephi.hbs.hotel.model.sql.request.CreateRoomSqlRequest;
import ru.mephi.hbs.hotel.model.sql.response.CreateRoomSqlResponse;
import ru.mephi.hbs.hotel.repository.CreateRoomRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static ru.mephi.hbs.hotel.exception.BusinessErrorType.HOTEL_NOT_FOUND;
import static ru.mephi.hbs.hotel.exception.BusinessErrorType.ROOM_NUMBER_ALREADY_EXISTS;

@ExtendWith(MockitoExtension.class)
class CreateRoomServiceTest {

    private static final long HOTEL_ID = 1L;
    private static final long ROOM_ID = 2L;
    private static final String NUMBER = "number";
    private static final CreateRoomApiRequest REQUEST = CreateRoomApiRequest.builder()
            .hotelId(HOTEL_ID)
            .number(NUMBER)
            .build();
    private static final CreateRoomSqlRequest SQL_REQUEST = CreateRoomSqlRequest.builder()
            .hotelId(HOTEL_ID)
            .number(NUMBER)
            .build();

    @Mock
    CreateRoomRepository createRoomRepository;

    @Mock
    ToSqlMapper<CreateRoomApiRequest, CreateRoomSqlRequest> createRoomSqlMapper;

    @Mock
    ToApiMapper<CreateRoomSqlResponse, CreateRoomApiResponse> createRoomApiMapper;

    @InjectMocks
    CreateRoomService createRoomService;

    @Test
    @DisplayName("Метод сохраняет номер существующего отеля и преобразует ответ")
    void createRoom_shouldSaveAndMapRoom() {
        CreateRoomSqlResponse row = CreateRoomSqlResponse.builder()
                .id(ROOM_ID)
                .hotelId(HOTEL_ID)
                .number(NUMBER)
                .build();
        CreateRoomApiResponse expected = CreateRoomApiResponse.builder()
                .id(ROOM_ID)
                .hotelId(HOTEL_ID)
                .number(NUMBER)
                .build();
        when(createRoomRepository.lockHotel(HOTEL_ID)).thenReturn(true);
        when(createRoomSqlMapper.toSql(REQUEST)).thenReturn(SQL_REQUEST);
        when(createRoomRepository.createRoom(SQL_REQUEST)).thenReturn(Optional.of(row));
        when(createRoomApiMapper.toApi(row)).thenReturn(expected);

        CreateRoomApiResponse response = createRoomService.createRoom(REQUEST);

        assertEquals(expected, response);
    }

    @Test
    @DisplayName("Метод отклоняет создание номера для отсутствующего отеля")
    void createRoom_shouldRejectMissingHotel() {
        when(createRoomRepository.lockHotel(HOTEL_ID)).thenReturn(false);

        BusinessLogicException exception = assertThrows(BusinessLogicException.class,
                () -> createRoomService.createRoom(REQUEST));

        assertEquals(HOTEL_NOT_FOUND, exception.getErrorType());
        verify(createRoomRepository).lockHotel(HOTEL_ID);
        verifyNoMoreInteractions(createRoomRepository);
        verifyNoInteractions(createRoomSqlMapper, createRoomApiMapper);
    }

    @Test
    @DisplayName("Метод отклоняет повторное обозначение номера в одном отеле")
    void createRoom_shouldRejectDuplicateRoomNumber() {
        when(createRoomRepository.lockHotel(HOTEL_ID)).thenReturn(true);
        when(createRoomSqlMapper.toSql(REQUEST)).thenReturn(SQL_REQUEST);
        when(createRoomRepository.createRoom(SQL_REQUEST)).thenReturn(Optional.empty());

        BusinessLogicException exception = assertThrows(BusinessLogicException.class,
                () -> createRoomService.createRoom(REQUEST));

        assertEquals(ROOM_NUMBER_ALREADY_EXISTS, exception.getErrorType());
        verifyNoInteractions(createRoomApiMapper);
    }

}
