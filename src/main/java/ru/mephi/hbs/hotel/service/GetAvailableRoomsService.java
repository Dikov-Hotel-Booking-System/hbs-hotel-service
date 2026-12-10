package ru.mephi.hbs.hotel.service;

import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mephi.hbs.hotel.exception.BusinessLogicException;
import ru.mephi.hbs.hotel.mapper.ToApiMapper;
import ru.mephi.hbs.hotel.model.api.request.GetAvailableRoomsApiRequest;
import ru.mephi.hbs.hotel.model.api.response.GetAvailableRoomsApiResponse;
import ru.mephi.hbs.hotel.model.api.response.GetAvailableRoomsApiResponse.AvailableRoomItemApiResponse;
import ru.mephi.hbs.hotel.model.sql.request.GetAvailableRoomsSqlRequest;
import ru.mephi.hbs.hotel.model.sql.request.RoomAvailabilityDatesSqlRequest;
import ru.mephi.hbs.hotel.model.sql.response.GetAvailableRoomsSqlResponse;
import ru.mephi.hbs.hotel.repository.GetAvailableRoomsRepository;

import java.util.List;

import static java.util.Objects.requireNonNullElse;
import static lombok.AccessLevel.PRIVATE;
import static org.springframework.transaction.annotation.Isolation.REPEATABLE_READ;
import static ru.mephi.hbs.hotel.exception.BusinessErrorType.INVALID_STAY_DATES;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = PRIVATE, makeFinal = true)
public class GetAvailableRoomsService {

    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 20;

    GetAvailableRoomsRepository getAvailableRoomsRepository;

    ToApiMapper<GetAvailableRoomsSqlResponse, AvailableRoomItemApiResponse> availableRoomItemApiMapper;

    @Transactional(readOnly = true, isolation = REPEATABLE_READ)
    public GetAvailableRoomsApiResponse getAvailableRooms(@Nonnull GetAvailableRoomsApiRequest request) {
        return getPage(request, SortOrder.ID);
    }

    @Transactional(readOnly = true, isolation = REPEATABLE_READ)
    public GetAvailableRoomsApiResponse getRecommendedRooms(@Nonnull GetAvailableRoomsApiRequest request) {
        return getPage(request, SortOrder.TIMES_BOOKED);
    }

    private GetAvailableRoomsApiResponse getPage(
            @Nonnull GetAvailableRoomsApiRequest request,
            @Nonnull SortOrder order
    ) {
        if (!request.startDate().isBefore(request.endDate())) {
            throw BusinessLogicException.of(INVALID_STAY_DATES);
        }

        int page = requireNonNullElse(request.page(), DEFAULT_PAGE);
        int size = requireNonNullElse(request.size(), DEFAULT_SIZE);

        RoomAvailabilityDatesSqlRequest dates = RoomAvailabilityDatesSqlRequest.builder()
                .startDate(request.startDate())
                .endDate(request.endDate())
                .build();

        List<AvailableRoomItemApiResponse> rooms = getAvailableRoomsRepository
                .getAvailableRooms(GetAvailableRoomsSqlRequest.builder()
                        .dates(dates)
                        .sortByTimesBooked(order == SortOrder.TIMES_BOOKED)
                        .limit(size)
                        .offset((long) page * size)
                        .build()
                )
                .stream()
                .map(availableRoomItemApiMapper::toApi)
                .toList();

        long totalElements = getAvailableRoomsRepository.countAvailableRooms(dates);

        return GetAvailableRoomsApiResponse.builder()
                .page(page)
                .size(size)
                .totalElements(totalElements)
                .totalPages(Math.ceilDiv(totalElements, size))
                .rooms(rooms)
                .build();
    }

    private enum SortOrder {
        ID,
        TIMES_BOOKED,
    }

}
