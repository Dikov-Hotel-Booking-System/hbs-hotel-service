package ru.mephi.hbs.hotel.service;

import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mephi.hbs.hotel.mapper.ToApiMapper;
import ru.mephi.hbs.hotel.model.api.request.GetRoomStatisticsApiRequest;
import ru.mephi.hbs.hotel.model.api.response.GetRoomStatisticsApiResponse;
import ru.mephi.hbs.hotel.model.api.response.GetRoomStatisticsApiResponse.RoomStatisticsItemApiResponse;
import ru.mephi.hbs.hotel.model.sql.request.GetRoomStatisticsSqlRequest;
import ru.mephi.hbs.hotel.model.sql.response.GetRoomStatisticsSqlResponse;
import ru.mephi.hbs.hotel.repository.GetRoomStatisticsRepository;

import java.util.List;

import static java.util.Objects.requireNonNullElse;
import static lombok.AccessLevel.PRIVATE;
import static org.springframework.transaction.annotation.Isolation.REPEATABLE_READ;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = PRIVATE, makeFinal = true)
public class GetRoomStatisticsService {

    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 20;

    GetRoomStatisticsRepository getRoomStatisticsRepository;

    ToApiMapper<GetRoomStatisticsSqlResponse, RoomStatisticsItemApiResponse> roomStatisticsItemApiMapper;

    @Transactional(readOnly = true, isolation = REPEATABLE_READ)
    public GetRoomStatisticsApiResponse getRoomStatistics(@Nonnull GetRoomStatisticsApiRequest request) {
        int page = requireNonNullElse(request.page(), DEFAULT_PAGE);
        int size = requireNonNullElse(request.size(), DEFAULT_SIZE);

        List<RoomStatisticsItemApiResponse> rooms = getRoomStatisticsRepository.getRoomStatistics(
                        GetRoomStatisticsSqlRequest.builder()
                                .limit(size)
                                .offset((long) page * size)
                                .build()
                )
                .stream()
                .map(roomStatisticsItemApiMapper::toApi)
                .toList();

        long totalElements = getRoomStatisticsRepository.countRooms();

        return GetRoomStatisticsApiResponse.builder()
                .page(page)
                .size(size)
                .totalElements(totalElements)
                .totalPages(Math.ceilDiv(totalElements, size))
                .rooms(rooms)
                .build();
    }

}
