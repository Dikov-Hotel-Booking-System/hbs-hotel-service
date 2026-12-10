package ru.mephi.hbs.hotel.service;

import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mephi.hbs.hotel.domainrule.UnreturnedRule;
import ru.mephi.hbs.hotel.mapper.ToApiMapper;
import ru.mephi.hbs.hotel.model.api.request.GetAvailableRoomsApiRequest;
import ru.mephi.hbs.hotel.model.api.response.GetAvailableRoomsApiResponse;
import ru.mephi.hbs.hotel.model.api.response.GetAvailableRoomsApiResponse.AvailableRoomItemApiResponse;
import ru.mephi.hbs.hotel.model.domainrule.request.StayDatesRuleRequest;
import ru.mephi.hbs.hotel.model.sql.request.GetAvailableRoomsSqlRequest;
import ru.mephi.hbs.hotel.model.sql.request.RoomAvailabilityDatesSqlRequest;
import ru.mephi.hbs.hotel.model.sql.response.GetAvailableRoomsSqlResponse;
import ru.mephi.hbs.hotel.repository.GetRecommendedRoomsRepositorySlice;

import java.util.List;

import static java.util.Objects.requireNonNullElse;
import static lombok.AccessLevel.PRIVATE;
import static org.springframework.transaction.annotation.Isolation.REPEATABLE_READ;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = PRIVATE, makeFinal = true)
public class GetRecommendedRoomsService {

    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 20;

    GetRecommendedRoomsRepositorySlice getRecommendedRoomsRepository;

    ToApiMapper<GetAvailableRoomsSqlResponse, AvailableRoomItemApiResponse> availableRoomItemApiMapper;

    UnreturnedRule<StayDatesRuleRequest> stayDatesRule;

    @Transactional(readOnly = true, isolation = REPEATABLE_READ)
    public GetAvailableRoomsApiResponse getRecommendedRooms(@Nonnull GetAvailableRoomsApiRequest request) {
        stayDatesRule.apply(StayDatesRuleRequest.builder()
                .startDate(request.startDate())
                .endDate(request.endDate())
                .build()
        );

        int page = requireNonNullElse(request.page(), DEFAULT_PAGE);
        int size = requireNonNullElse(request.size(), DEFAULT_SIZE);

        RoomAvailabilityDatesSqlRequest dates = RoomAvailabilityDatesSqlRequest.builder()
                .startDate(request.startDate())
                .endDate(request.endDate())
                .build();

        List<AvailableRoomItemApiResponse> rooms = getRecommendedRoomsRepository
                .getRecommendedRooms(GetAvailableRoomsSqlRequest.builder()
                        .dates(dates)
                        .limit(size)
                        .offset((long) page * size)
                        .build()
                )
                .stream()
                .map(availableRoomItemApiMapper::toApi)
                .toList();

        long totalElements = getRecommendedRoomsRepository.countAvailableRooms(dates);

        return GetAvailableRoomsApiResponse.builder()
                .page(page)
                .size(size)
                .totalElements(totalElements)
                .totalPages(Math.ceilDiv(totalElements, size))
                .rooms(rooms)
                .build();
    }

}
