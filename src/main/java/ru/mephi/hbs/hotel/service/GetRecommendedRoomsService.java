package ru.mephi.hbs.hotel.service;

import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mephi.hbs.hotel.domainrule.StayDatesRule;
import ru.mephi.hbs.hotel.mapper.ToApiMapper;
import ru.mephi.hbs.hotel.model.api.request.GetRecommendedRoomsApiRequest;
import ru.mephi.hbs.hotel.model.api.response.GetRecommendedRoomsApiResponse;
import ru.mephi.hbs.hotel.model.api.response.GetRecommendedRoomsApiResponse.RecommendedRoomItemApiResponse;
import ru.mephi.hbs.hotel.model.domainrule.request.StayDatesRuleRequest;
import ru.mephi.hbs.hotel.model.sql.request.GetRecommendedRoomsSqlRequest;
import ru.mephi.hbs.hotel.model.sql.request.RecommendedRoomDatesSqlRequest;
import ru.mephi.hbs.hotel.model.sql.response.GetRecommendedRoomsSqlResponse;
import ru.mephi.hbs.hotel.repository.GetRecommendedRoomsRepository;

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

    GetRecommendedRoomsRepository getRecommendedRoomsRepository;

    ToApiMapper<GetRecommendedRoomsSqlResponse, RecommendedRoomItemApiResponse> recommendedRoomItemApiMapper;

    StayDatesRule stayDatesRule;

    @Transactional(readOnly = true, isolation = REPEATABLE_READ)
    public GetRecommendedRoomsApiResponse getRecommendedRooms(@Nonnull GetRecommendedRoomsApiRequest request) {
        stayDatesRule.validate(StayDatesRuleRequest.builder()
                .startDate(request.startDate())
                .endDate(request.endDate())
                .build()
        );

        int page = requireNonNullElse(request.page(), DEFAULT_PAGE);
        int size = requireNonNullElse(request.size(), DEFAULT_SIZE);

        RecommendedRoomDatesSqlRequest dates = RecommendedRoomDatesSqlRequest.builder()
                .startDate(request.startDate())
                .endDate(request.endDate())
                .build();

        List<RecommendedRoomItemApiResponse> rooms = getRecommendedRoomsRepository
                .getRecommendedRooms(GetRecommendedRoomsSqlRequest.builder()
                        .dates(dates)
                        .limit(size)
                        .offset((long) page * size)
                        .build()
                )
                .stream()
                .map(recommendedRoomItemApiMapper::toApi)
                .toList();

        long totalElements = getRecommendedRoomsRepository.countRecommendedRooms(dates);

        return GetRecommendedRoomsApiResponse.builder()
                .page(page)
                .size(size)
                .totalElements(totalElements)
                .totalPages(Math.ceilDiv(totalElements, size))
                .rooms(rooms)
                .build();
    }

}
