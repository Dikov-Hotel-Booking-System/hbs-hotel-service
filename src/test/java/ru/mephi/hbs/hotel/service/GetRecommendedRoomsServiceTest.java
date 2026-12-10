package ru.mephi.hbs.hotel.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.mephi.hbs.hotel.domainrule.StayDatesRule;
import ru.mephi.hbs.hotel.exception.BusinessLogicException;
import ru.mephi.hbs.hotel.mapper.ToApiMapper;
import ru.mephi.hbs.hotel.model.api.request.GetRecommendedRoomsApiRequest;
import ru.mephi.hbs.hotel.model.api.response.GetRecommendedRoomsApiResponse;
import ru.mephi.hbs.hotel.model.api.response.GetRecommendedRoomsApiResponse.RecommendedRoomItemApiResponse;
import ru.mephi.hbs.hotel.model.domainrule.request.StayDatesRuleRequest;
import ru.mephi.hbs.hotel.model.sql.request.GetRecommendedRoomsSqlRequest;
import ru.mephi.hbs.hotel.model.sql.request.RecommendedRoomDatesSqlRequest;
import ru.mephi.hbs.hotel.model.sql.response.GetRecommendedRoomsSqlResponse;
import ru.mephi.hbs.hotel.repository.GetRecommendedRoomsRepository;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static ru.mephi.hbs.hotel.exception.BusinessErrorType.INVALID_STAY_DATES;

@ExtendWith(MockitoExtension.class)
class GetRecommendedRoomsServiceTest {

    private static final LocalDate START_DATE = LocalDate.of(2026, 12, 5);
    private static final LocalDate END_DATE = START_DATE.plusDays(1);
    private static final int DEFAULT_SIZE = 20;
    private static final long ROOM_ID = 1L;
    private static final long HOTEL_ID = 2L;
    private static final String NUMBER = "number";

    @Mock
    GetRecommendedRoomsRepository getRecommendedRoomsRepository;

    @Mock
    ToApiMapper<GetRecommendedRoomsSqlResponse, RecommendedRoomItemApiResponse> recommendedRoomItemApiMapper;

    @Mock
    StayDatesRule stayDatesRule;

    @InjectMocks
    GetRecommendedRoomsService getRecommendedRoomsService;

    @Test
    @DisplayName("Метод возвращает страницу рекомендаций с параметрами по умолчанию")
    void usesDefaultPaginationForRecommendations() {
        GetRecommendedRoomsApiRequest request = GetRecommendedRoomsApiRequest.builder()
                .startDate(START_DATE)
                .endDate(END_DATE)
                .build();
        RecommendedRoomDatesSqlRequest dates = RecommendedRoomDatesSqlRequest.builder()
                .startDate(START_DATE)
                .endDate(END_DATE)
                .build();
        GetRecommendedRoomsSqlRequest sqlRequest = GetRecommendedRoomsSqlRequest.builder()
                .dates(dates)
                .limit(DEFAULT_SIZE)
                .offset(0L)
                .build();
        GetRecommendedRoomsSqlResponse row = GetRecommendedRoomsSqlResponse.builder()
                .id(ROOM_ID)
                .hotelId(HOTEL_ID)
                .number(NUMBER)
                .build();
        RecommendedRoomItemApiResponse room = RecommendedRoomItemApiResponse.builder()
                .id(ROOM_ID)
                .hotelId(HOTEL_ID)
                .number(NUMBER)
                .build();
        when(getRecommendedRoomsRepository.getRecommendedRooms(sqlRequest)).thenReturn(List.of(row));
        when(getRecommendedRoomsRepository.countRecommendedRooms(dates)).thenReturn(1L);
        when(recommendedRoomItemApiMapper.toApi(row)).thenReturn(room);

        GetRecommendedRoomsApiResponse response = getRecommendedRoomsService.getRecommendedRooms(request);

        assertEquals(0, response.page());
        assertEquals(DEFAULT_SIZE, response.size());
        assertEquals(1L, response.totalElements());
        assertEquals(1L, response.totalPages());
        assertEquals(List.of(room), response.rooms());
    }

    @Test
    @DisplayName("При ошибке правила дат метод не запрашивает рекомендации")
    void rejectsInvalidStayDatesBeforeQuery() {
        GetRecommendedRoomsApiRequest request = GetRecommendedRoomsApiRequest.builder()
                .startDate(START_DATE)
                .endDate(START_DATE)
                .build();
        StayDatesRuleRequest ruleRequest = StayDatesRuleRequest.builder()
                .startDate(START_DATE)
                .endDate(START_DATE)
                .build();
        doThrow(BusinessLogicException.of(INVALID_STAY_DATES)).when(stayDatesRule).validate(ruleRequest);

        BusinessLogicException exception = assertThrows(BusinessLogicException.class,
                () -> getRecommendedRoomsService.getRecommendedRooms(request));

        assertEquals(INVALID_STAY_DATES, exception.getErrorType());
        verifyNoInteractions(getRecommendedRoomsRepository, recommendedRoomItemApiMapper);
    }

}
