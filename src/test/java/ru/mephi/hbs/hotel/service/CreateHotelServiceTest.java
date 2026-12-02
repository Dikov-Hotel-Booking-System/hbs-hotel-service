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
import ru.mephi.hbs.hotel.model.api.request.CreateHotelApiRequest;
import ru.mephi.hbs.hotel.model.api.response.CreateHotelApiResponse;
import ru.mephi.hbs.hotel.model.sql.request.CreateHotelSqlRequest;
import ru.mephi.hbs.hotel.model.sql.response.CreateHotelSqlResponse;
import ru.mephi.hbs.hotel.repository.CreateHotelRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static ru.mephi.hbs.hotel.exception.ErrorType.HOTEL_ADDRESS_ALREADY_EXISTS;

@ExtendWith(MockitoExtension.class)
class CreateHotelServiceTest {

    private static final long HOTEL_ID = 1L;
    private static final String NAME = "name";
    private static final String ADDRESS = "address";

    @Mock
    CreateHotelRepository createHotelRepository;

    @Mock
    ToSqlMapper<CreateHotelApiRequest, CreateHotelSqlRequest> createHotelSqlMapper;

    @Mock
    ToApiMapper<CreateHotelSqlResponse, CreateHotelApiResponse> createHotelApiMapper;

    @InjectMocks
    CreateHotelService createHotelService;

    @Test
    @DisplayName("Метод сохраняет отель и преобразует результат")
    void createHotel_shouldSaveAndMapHotel() {
        CreateHotelApiRequest request = CreateHotelApiRequest.builder()
                .name(NAME)
                .address(ADDRESS)
                .build();
        CreateHotelSqlRequest sqlRequest = CreateHotelSqlRequest.builder()
                .name(NAME)
                .address(ADDRESS)
                .build();
        CreateHotelSqlResponse sqlResponse = CreateHotelSqlResponse.builder()
                .id(HOTEL_ID)
                .name(NAME)
                .address(ADDRESS)
                .build();
        CreateHotelApiResponse expected = CreateHotelApiResponse.builder()
                .id(HOTEL_ID)
                .name(NAME)
                .address(ADDRESS)
                .build();

        when(createHotelSqlMapper.toSql(request)).thenReturn(sqlRequest);
        when(createHotelRepository.createHotel(sqlRequest)).thenReturn(Optional.of(sqlResponse));
        when(createHotelApiMapper.toApi(sqlResponse)).thenReturn(expected);

        CreateHotelApiResponse response = createHotelService.createHotel(request);

        assertEquals(expected, response);
        verify(createHotelRepository).existsByAddress(ADDRESS);
    }

    @Test
    @DisplayName("Метод отклоняет создание отеля с существующим адресом")
    void createHotel_shouldRejectExistingAddressBeforeInsert() {
        CreateHotelApiRequest request = CreateHotelApiRequest.builder()
                .name(NAME)
                .address(ADDRESS)
                .build();
        when(createHotelRepository.existsByAddress(ADDRESS)).thenReturn(true);

        BusinessLogicException exception = assertThrows(BusinessLogicException.class,
                () -> createHotelService.createHotel(request));

        assertEquals(HOTEL_ADDRESS_ALREADY_EXISTS, exception.getErrorType());
        verify(createHotelRepository).existsByAddress(ADDRESS);
        verifyNoMoreInteractions(createHotelRepository);
        verifyNoInteractions(createHotelSqlMapper, createHotelApiMapper);
    }

    @Test
    @DisplayName("Метод отклоняет создание отеля, если адрес уже занял другой запрос")
    void createHotel_shouldRejectAddressConflictDuringInsert() {
        CreateHotelApiRequest request = CreateHotelApiRequest.builder()
                .name(NAME)
                .address(ADDRESS)
                .build();
        CreateHotelSqlRequest sqlRequest = CreateHotelSqlRequest.builder()
                .name(NAME)
                .address(ADDRESS)
                .build();
        when(createHotelSqlMapper.toSql(request)).thenReturn(sqlRequest);
        when(createHotelRepository.createHotel(sqlRequest)).thenReturn(Optional.empty());

        BusinessLogicException exception = assertThrows(BusinessLogicException.class,
                () -> createHotelService.createHotel(request));

        assertEquals(HOTEL_ADDRESS_ALREADY_EXISTS, exception.getErrorType());
        verifyNoInteractions(createHotelApiMapper);
    }

}
