package ru.mephi.hbs.hotel.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.mephi.hbs.hotel.domainrule.StayDatesRule;
import ru.mephi.hbs.hotel.exception.BusinessLogicException;
import ru.mephi.hbs.hotel.model.api.request.ReleaseRoomApiRequest;
import ru.mephi.hbs.hotel.model.domainrule.request.StayDatesRuleRequest;
import ru.mephi.hbs.hotel.model.sql.request.ReleaseRoomSqlRequest;
import ru.mephi.hbs.hotel.repository.ReleaseRoomRepository;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verifyNoInteractions;
import static ru.mephi.hbs.hotel.exception.BusinessErrorType.INVALID_STAY_DATES;

@ExtendWith(MockitoExtension.class)
class ReleaseRoomServiceTest {

    private static final long ROOM_ID = 1L;
    private static final long BOOKING_ID = 2L;
    private static final LocalDate START_DATE = LocalDate.of(2026, 12, 21);
    private static final LocalDate END_DATE = START_DATE.plusDays(1);

    @Mock
    ReleaseRoomRepository releaseRoomRepository;
    @Mock
    StayDatesRule stayDatesRule;
    @InjectMocks
    ReleaseRoomService releaseRoomService;

    @Test
    @DisplayName("Освобождает резерв по идентификаторам номера и брони после проверки дат")
    void releasesReservationAfterValidatingDates() {
        ReleaseRoomApiRequest request = ReleaseRoomApiRequest.builder()
                .bookingId(BOOKING_ID)
                .startDate(START_DATE)
                .endDate(END_DATE)
                .build();
        StayDatesRuleRequest dates = StayDatesRuleRequest.builder()
                .startDate(START_DATE)
                .endDate(END_DATE)
                .build();
        ReleaseRoomSqlRequest sqlRequest = ReleaseRoomSqlRequest.builder()
                .roomId(ROOM_ID)
                .bookingId(BOOKING_ID)
                .startDate(START_DATE)
                .endDate(END_DATE)
                .build();

        releaseRoomService.releaseRoom(ROOM_ID, request);

        InOrder order = inOrder(stayDatesRule, releaseRoomRepository);
        order.verify(stayDatesRule).validate(dates);
        order.verify(releaseRoomRepository).releaseRoom(sqlRequest);
    }

    @Test
    @DisplayName("При недопустимых датах не обращается к репозиторию")
    void rejectsInvalidDatesWithoutAccessingRepository() {
        ReleaseRoomApiRequest request = ReleaseRoomApiRequest.builder()
                .bookingId(BOOKING_ID)
                .startDate(START_DATE)
                .endDate(START_DATE)
                .build();
        StayDatesRuleRequest dates = StayDatesRuleRequest.builder()
                .startDate(START_DATE)
                .endDate(START_DATE)
                .build();
        doThrow(BusinessLogicException.of(INVALID_STAY_DATES)).when(stayDatesRule).validate(dates);

        BusinessLogicException exception = assertThrows(BusinessLogicException.class,
                () -> releaseRoomService.releaseRoom(ROOM_ID, request));

        assertEquals(INVALID_STAY_DATES, exception.getErrorType());
        verifyNoInteractions(releaseRoomRepository);
    }

}
