package ru.mephi.hbs.hotel.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.mephi.hbs.hotel.exception.BusinessLogicException;
import ru.mephi.hbs.hotel.mapper.ToApiMapper;
import ru.mephi.hbs.hotel.model.api.request.GetAvailableRoomsApiRequest;
import ru.mephi.hbs.hotel.model.api.response.GetAvailableRoomsApiResponse;
import ru.mephi.hbs.hotel.model.api.response.GetAvailableRoomsApiResponse.AvailableRoomItemApiResponse;
import ru.mephi.hbs.hotel.model.sql.request.GetAvailableRoomsSqlRequest;
import ru.mephi.hbs.hotel.model.sql.request.RoomAvailabilityDatesSqlRequest;
import ru.mephi.hbs.hotel.model.sql.response.GetAvailableRoomsSqlResponse;
import ru.mephi.hbs.hotel.repository.GetAvailableRoomsRepository;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static ru.mephi.hbs.hotel.exception.BusinessErrorType.INVALID_STAY_DATES;

@ExtendWith(MockitoExtension.class)
class GetAvailableRoomsServiceTest {

    private static final LocalDate START_DATE = LocalDate.of(2026, 12, 5);
    private static final LocalDate END_DATE = START_DATE.plusDays(1);
    private static final int DEFAULT_SIZE = 20;
    private static final long ROOM_ID = 1L;
    private static final long HOTEL_ID = 2L;
    private static final String NUMBER = "number";
    private static final RoomAvailabilityDatesSqlRequest DATES = RoomAvailabilityDatesSqlRequest.builder()
            .startDate(START_DATE)
            .endDate(END_DATE)
            .build();

    @Mock
    GetAvailableRoomsRepository getAvailableRoomsRepository;

    @Mock
    ToApiMapper<GetAvailableRoomsSqlResponse, AvailableRoomItemApiResponse> availableRoomItemApiMapper;

    @InjectMocks
    GetAvailableRoomsService getAvailableRoomsService;

    @Test
    @DisplayName("Метод использует заданные даты и параметры страницы для выборки")
    void returnsRequestedPage() {
        int page = 2;
        int size = 2;
        long totalElements = 5L;
        GetAvailableRoomsApiRequest request = GetAvailableRoomsApiRequest.builder()
                .startDate(START_DATE)
                .endDate(END_DATE)
                .page(page)
                .size(size)
                .build();
        GetAvailableRoomsSqlRequest sqlRequest = GetAvailableRoomsSqlRequest.builder()
                .dates(DATES)
                .limit(size)
                .offset(4L)
                .build();
        GetAvailableRoomsSqlResponse row = GetAvailableRoomsSqlResponse.builder()
                .id(ROOM_ID)
                .hotelId(HOTEL_ID)
                .number(NUMBER)
                .build();
        AvailableRoomItemApiResponse room = AvailableRoomItemApiResponse.builder()
                .id(ROOM_ID)
                .hotelId(HOTEL_ID)
                .number(NUMBER)
                .build();
        when(getAvailableRoomsRepository.getAvailableRooms(sqlRequest)).thenReturn(List.of(row));
        when(getAvailableRoomsRepository.countAvailableRooms(DATES)).thenReturn(totalElements);
        when(availableRoomItemApiMapper.toApi(row)).thenReturn(room);

        GetAvailableRoomsApiResponse response = getAvailableRoomsService.getAvailableRooms(request);

        assertEquals(page, response.page());
        assertEquals(size, response.size());
        assertEquals(totalElements, response.totalElements());
        assertEquals(3L, response.totalPages());
        assertEquals(List.of(room), response.rooms());
    }

    @Test
    @DisplayName("Метод подставляет значения по умолчанию и возвращает пустую страницу")
    void returnsEmptyPageWithDefaultPagination() {
        GetAvailableRoomsApiRequest request = GetAvailableRoomsApiRequest.builder()
                .startDate(START_DATE)
                .endDate(END_DATE)
                .build();
        GetAvailableRoomsSqlRequest sqlRequest = GetAvailableRoomsSqlRequest.builder()
                .dates(DATES)
                .limit(DEFAULT_SIZE)
                .offset(0L)
                .build();
        when(getAvailableRoomsRepository.getAvailableRooms(sqlRequest)).thenReturn(List.of());
        when(getAvailableRoomsRepository.countAvailableRooms(DATES)).thenReturn(0L);

        GetAvailableRoomsApiResponse response = getAvailableRoomsService.getAvailableRooms(request);

        assertEquals(0, response.page());
        assertEquals(DEFAULT_SIZE, response.size());
        assertEquals(0L, response.totalElements());
        assertEquals(0L, response.totalPages());
        assertEquals(List.of(), response.rooms());
        verifyNoInteractions(availableRoomItemApiMapper);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    @DisplayName("Метод отклоняет выезд в день заезда или раньше")
    void rejectsInvalidStayDates(int checkoutOffset) {
        GetAvailableRoomsApiRequest request = GetAvailableRoomsApiRequest.builder()
                .startDate(START_DATE)
                .endDate(START_DATE.plusDays(checkoutOffset))
                .build();

        BusinessLogicException exception = assertThrows(BusinessLogicException.class,
                () -> getAvailableRoomsService.getAvailableRooms(request));

        assertEquals(INVALID_STAY_DATES, exception.getErrorType());
        verifyNoInteractions(getAvailableRoomsRepository, availableRoomItemApiMapper);
    }

    @Test
    @DisplayName("Метод рекомендаций запрашивает свободные номера в порядке числа бронирований")
    void requestsRecommendationsSortedByTimesBooked() {
        GetAvailableRoomsApiRequest request = GetAvailableRoomsApiRequest.builder()
                .startDate(START_DATE)
                .endDate(END_DATE)
                .build();
        GetAvailableRoomsSqlRequest sqlRequest = GetAvailableRoomsSqlRequest.builder()
                .dates(DATES)
                .sortByTimesBooked(true)
                .limit(DEFAULT_SIZE)
                .offset(0L)
                .build();
        when(getAvailableRoomsRepository.getAvailableRooms(sqlRequest)).thenReturn(List.of());
        when(getAvailableRoomsRepository.countAvailableRooms(DATES)).thenReturn(0L);

        GetAvailableRoomsApiResponse response = getAvailableRoomsService.getRecommendedRooms(request);

        assertEquals(DEFAULT_SIZE, response.size());
        assertEquals(List.of(), response.rooms());
    }

    @Test
    @DisplayName("Метод рекомендаций отклоняет одинаковые даты заезда и выезда")
    void rejectsRecommendationsWithInvalidDates() {
        GetAvailableRoomsApiRequest request = GetAvailableRoomsApiRequest.builder()
                .startDate(START_DATE)
                .endDate(START_DATE)
                .build();

        BusinessLogicException exception = assertThrows(BusinessLogicException.class,
                () -> getAvailableRoomsService.getRecommendedRooms(request));

        assertEquals(INVALID_STAY_DATES, exception.getErrorType());
        verifyNoInteractions(getAvailableRoomsRepository, availableRoomItemApiMapper);
    }

}
