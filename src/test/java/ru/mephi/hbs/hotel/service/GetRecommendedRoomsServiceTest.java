package ru.mephi.hbs.hotel.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.mephi.hbs.hotel.domainrule.UnreturnedRule;
import ru.mephi.hbs.hotel.exception.BusinessLogicException;
import ru.mephi.hbs.hotel.mapper.ToApiMapper;
import ru.mephi.hbs.hotel.model.api.request.GetAvailableRoomsApiRequest;
import ru.mephi.hbs.hotel.model.api.response.GetAvailableRoomsApiResponse;
import ru.mephi.hbs.hotel.model.api.response.GetAvailableRoomsApiResponse.AvailableRoomItemApiResponse;
import ru.mephi.hbs.hotel.model.domainrule.request.StayDatesRuleRequest;
import ru.mephi.hbs.hotel.model.sql.request.GetAvailableRoomsSqlRequest;
import ru.mephi.hbs.hotel.model.sql.request.RoomAvailabilityDatesSqlRequest;
import ru.mephi.hbs.hotel.model.sql.response.GetAvailableRoomsSqlResponse;
import ru.mephi.hbs.hotel.repository.GetRecommendedRoomsRepositorySlice;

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

    @Mock
    GetRecommendedRoomsRepositorySlice getRecommendedRoomsRepository;

    @Mock
    ToApiMapper<GetAvailableRoomsSqlResponse, AvailableRoomItemApiResponse> availableRoomItemApiMapper;

    @Mock
    UnreturnedRule<StayDatesRuleRequest> stayDatesRule;

    @InjectMocks
    GetRecommendedRoomsService getRecommendedRoomsService;

    @Test
    @DisplayName("Метод возвращает страницу рекомендаций с параметрами по умолчанию")
    void usesDefaultPaginationForRecommendations() {
        GetAvailableRoomsApiRequest request = GetAvailableRoomsApiRequest.builder()
                .startDate(START_DATE)
                .endDate(END_DATE)
                .build();
        RoomAvailabilityDatesSqlRequest dates = RoomAvailabilityDatesSqlRequest.builder()
                .startDate(START_DATE)
                .endDate(END_DATE)
                .build();
        GetAvailableRoomsSqlRequest sqlRequest = GetAvailableRoomsSqlRequest.builder()
                .dates(dates)
                .limit(DEFAULT_SIZE)
                .offset(0L)
                .build();
        when(getRecommendedRoomsRepository.getRecommendedRooms(sqlRequest)).thenReturn(List.of());
        when(getRecommendedRoomsRepository.countAvailableRooms(dates)).thenReturn(0L);

        GetAvailableRoomsApiResponse response = getRecommendedRoomsService.getRecommendedRooms(request);

        assertEquals(DEFAULT_SIZE, response.size());
        assertEquals(List.of(), response.rooms());
    }

    @Test
    @DisplayName("При ошибке правила дат метод не запрашивает рекомендации")
    void rejectsInvalidStayDatesBeforeQuery() {
        GetAvailableRoomsApiRequest request = GetAvailableRoomsApiRequest.builder()
                .startDate(START_DATE)
                .endDate(START_DATE)
                .build();
        StayDatesRuleRequest ruleRequest = StayDatesRuleRequest.builder()
                .startDate(START_DATE)
                .endDate(START_DATE)
                .build();
        doThrow(BusinessLogicException.of(INVALID_STAY_DATES)).when(stayDatesRule).apply(ruleRequest);

        BusinessLogicException exception = assertThrows(BusinessLogicException.class,
                () -> getRecommendedRoomsService.getRecommendedRooms(request));

        assertEquals(INVALID_STAY_DATES, exception.getErrorType());
        verifyNoInteractions(getRecommendedRoomsRepository, availableRoomItemApiMapper);
    }

}
