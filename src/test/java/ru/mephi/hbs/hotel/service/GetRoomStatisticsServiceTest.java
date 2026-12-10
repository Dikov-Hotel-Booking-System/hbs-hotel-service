package ru.mephi.hbs.hotel.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.mephi.hbs.hotel.mapper.ToApiMapper;
import ru.mephi.hbs.hotel.model.api.request.GetRoomStatisticsApiRequest;
import ru.mephi.hbs.hotel.model.api.response.GetRoomStatisticsApiResponse;
import ru.mephi.hbs.hotel.model.api.response.GetRoomStatisticsApiResponse.RoomStatisticsItemApiResponse;
import ru.mephi.hbs.hotel.model.sql.request.GetRoomStatisticsSqlRequest;
import ru.mephi.hbs.hotel.model.sql.response.GetRoomStatisticsSqlResponse;
import ru.mephi.hbs.hotel.repository.GetRoomStatisticsRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetRoomStatisticsServiceTest {

    private static final int FIRST_PAGE = 0;
    private static final int DEFAULT_SIZE = 20;
    private static final long ROOM_ID = 1L;
    private static final long HOTEL_ID = 2L;
    private static final String NUMBER = "number";
    private static final int TIMES_BOOKED = 3;
    private static final GetRoomStatisticsSqlResponse ROW = GetRoomStatisticsSqlResponse.builder()
            .id(ROOM_ID)
            .hotelId(HOTEL_ID)
            .number(NUMBER)
            .timesBooked(TIMES_BOOKED)
            .build();
    private static final RoomStatisticsItemApiResponse ROOM = RoomStatisticsItemApiResponse.builder()
            .id(ROOM_ID)
            .hotelId(HOTEL_ID)
            .number(NUMBER)
            .timesBooked(TIMES_BOOKED)
            .build();

    @Mock
    GetRoomStatisticsRepository getRoomStatisticsRepository;

    @Mock
    ToApiMapper<GetRoomStatisticsSqlResponse, RoomStatisticsItemApiResponse> roomStatisticsItemApiMapper;

    @InjectMocks
    GetRoomStatisticsService getRoomStatisticsService;

    @Test
    @DisplayName("Метод подставляет параметры по умолчанию и возвращает статистику")
    void usesDefaultsAndMapsStatistics() {
        GetRoomStatisticsSqlRequest sqlRequest = GetRoomStatisticsSqlRequest.builder()
                .limit(DEFAULT_SIZE)
                .offset(0L)
                .build();
        long totalElements = 1L;
        when(getRoomStatisticsRepository.getRoomStatistics(sqlRequest)).thenReturn(List.of(ROW));
        when(getRoomStatisticsRepository.countRooms()).thenReturn(totalElements);
        when(roomStatisticsItemApiMapper.toApi(ROW)).thenReturn(ROOM);

        GetRoomStatisticsApiResponse response = getRoomStatisticsService.getRoomStatistics(
                new GetRoomStatisticsApiRequest(null, null)
        );

        assertEquals(FIRST_PAGE, response.page());
        assertEquals(DEFAULT_SIZE, response.size());
        assertEquals(totalElements, response.totalElements());
        assertEquals(1L, response.totalPages());
        assertEquals(List.of(ROOM), response.rooms());
    }

    @Test
    @DisplayName("Метод смещает выборку и округляет число страниц вверх")
    void usesRequestedPageAndRoundsTotalPagesUp() {
        int page = 1;
        int size = 2;
        long totalElements = 3L;
        GetRoomStatisticsSqlRequest sqlRequest = GetRoomStatisticsSqlRequest.builder()
                .limit(size)
                .offset(2L)
                .build();
        when(getRoomStatisticsRepository.getRoomStatistics(sqlRequest)).thenReturn(List.of(ROW));
        when(getRoomStatisticsRepository.countRooms()).thenReturn(totalElements);
        when(roomStatisticsItemApiMapper.toApi(ROW)).thenReturn(ROOM);

        GetRoomStatisticsApiResponse response = getRoomStatisticsService.getRoomStatistics(
                GetRoomStatisticsApiRequest.builder()
                        .page(page)
                        .size(size)
                        .build()
        );

        assertEquals(page, response.page());
        assertEquals(size, response.size());
        assertEquals(totalElements, response.totalElements());
        assertEquals(2L, response.totalPages());
        assertEquals(List.of(ROOM), response.rooms());
    }

    @Test
    @DisplayName("Метод возвращает пустую страницу и рассчитывает большое смещение без переполнения")
    void returnsEmptyPageForLargeOffset() {
        int page = Integer.MAX_VALUE;
        int size = 100;
        long totalElements = 0L;
        GetRoomStatisticsSqlRequest sqlRequest = GetRoomStatisticsSqlRequest.builder()
                .limit(size)
                .offset(214_748_364_700L)
                .build();
        when(getRoomStatisticsRepository.getRoomStatistics(sqlRequest)).thenReturn(List.of());
        when(getRoomStatisticsRepository.countRooms()).thenReturn(totalElements);

        GetRoomStatisticsApiResponse response = getRoomStatisticsService.getRoomStatistics(
                GetRoomStatisticsApiRequest.builder()
                        .page(page)
                        .size(size)
                        .build()
        );

        assertEquals(page, response.page());
        assertEquals(size, response.size());
        assertEquals(totalElements, response.totalElements());
        assertEquals(0L, response.totalPages());
        assertEquals(List.of(), response.rooms());
        verifyNoInteractions(roomStatisticsItemApiMapper);
    }

}
