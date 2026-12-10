package ru.mephi.hbs.hotel.service;

import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.mephi.hbs.hotel.domainrule.StayDatesRule;
import ru.mephi.hbs.hotel.model.api.request.ReleaseRoomApiRequest;
import ru.mephi.hbs.hotel.model.domainrule.request.StayDatesRuleRequest;
import ru.mephi.hbs.hotel.model.sql.request.ReleaseRoomSqlRequest;
import ru.mephi.hbs.hotel.repository.ReleaseRoomRepository;

import static lombok.AccessLevel.PRIVATE;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = PRIVATE, makeFinal = true)
public class ReleaseRoomService {

    ReleaseRoomRepository releaseRoomRepository;

    StayDatesRule stayDatesRule;

    public void releaseRoom(long roomId, @Nonnull ReleaseRoomApiRequest request) {
        StayDatesRuleRequest dates = StayDatesRuleRequest.builder()
                .startDate(request.startDate())
                .endDate(request.endDate())
                .build();
        stayDatesRule.validate(dates);

        ReleaseRoomSqlRequest sqlRequest = ReleaseRoomSqlRequest.builder()
                .roomId(roomId)
                .bookingId(request.bookingId())
                .startDate(request.startDate())
                .endDate(request.endDate())
                .build();
        releaseRoomRepository.releaseRoom(sqlRequest);

        log.info("Processed room release for bookingId={} and roomId={}", request.bookingId(), roomId);
    }

}
