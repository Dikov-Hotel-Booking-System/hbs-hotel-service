package ru.mephi.hbs.hotel.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.mephi.hbs.hotel.annotation.Admin;
import ru.mephi.hbs.hotel.model.api.request.CreateRoomApiRequest;
import ru.mephi.hbs.hotel.model.api.request.GetAvailableRoomsApiRequest;
import ru.mephi.hbs.hotel.model.api.request.GetRecommendedRoomsApiRequest;
import ru.mephi.hbs.hotel.model.api.request.GetRoomStatisticsApiRequest;
import ru.mephi.hbs.hotel.model.api.request.ReleaseRoomApiRequest;
import ru.mephi.hbs.hotel.model.api.response.CreateRoomApiResponse;
import ru.mephi.hbs.hotel.model.api.response.GetAvailableRoomsApiResponse;
import ru.mephi.hbs.hotel.model.api.response.GetRecommendedRoomsApiResponse;
import ru.mephi.hbs.hotel.model.api.response.GetRoomStatisticsApiResponse;
import ru.mephi.hbs.hotel.service.CreateRoomService;
import ru.mephi.hbs.hotel.service.DeleteRoomService;
import ru.mephi.hbs.hotel.service.GetAvailableRoomsService;
import ru.mephi.hbs.hotel.service.GetRecommendedRoomsService;
import ru.mephi.hbs.hotel.service.GetRoomStatisticsService;
import ru.mephi.hbs.hotel.service.ReleaseRoomService;

import static lombok.AccessLevel.PRIVATE;
import static org.springframework.http.HttpStatus.CREATED;
import static ru.mephi.hbs.hotel.config.OpenApiConfig.INTERNAL_BASIC_AUTH;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = PRIVATE, makeFinal = true)
public class RoomController {

    public static final String BASE = "/api/rooms";
    public static final String GET_RECOMMENDED_ROOMS = BASE + "/recommend";
    public static final String GET_ROOM_STATISTICS = BASE + "/statistics";
    public static final String RELEASE_ROOM = BASE + "/{id}/release";

    CreateRoomService createRoomService;
    DeleteRoomService deleteRoomService;
    GetAvailableRoomsService getAvailableRoomsService;
    GetRecommendedRoomsService getRecommendedRoomsService;
    GetRoomStatisticsService getRoomStatisticsService;
    ReleaseRoomService releaseRoomService;

    @GetMapping(BASE)
    @Operation(summary = "получение списка свободных номеров на заданные даты")
    public ResponseEntity<GetAvailableRoomsApiResponse> getAvailableRooms(
            @ModelAttribute @Valid GetAvailableRoomsApiRequest request
    ) {
        return ResponseEntity.ok(getAvailableRoomsService.getAvailableRooms(request));
    }

    @GetMapping(GET_RECOMMENDED_ROOMS)
    @Operation(summary = "получение списка рекомендованных номеров на заданные даты")
    public ResponseEntity<GetRecommendedRoomsApiResponse> getRecommendedRooms(
            @ModelAttribute @Valid GetRecommendedRoomsApiRequest request
    ) {
        return ResponseEntity.ok(getRecommendedRoomsService.getRecommendedRooms(request));
    }

    @Admin
    @PostMapping(BASE)
    @Operation(summary = "добавление номера в отель")
    public ResponseEntity<CreateRoomApiResponse> createRoom(@RequestBody @Valid CreateRoomApiRequest request) {
        return ResponseEntity.status(CREATED).body(createRoomService.createRoom(request));
    }

    @Admin
    @DeleteMapping(BASE)
    @Operation(summary = "удаление номера")
    public ResponseEntity<Void> deleteRoom(@RequestParam("id") @Positive long id) {
        deleteRoomService.deleteRoom(id);

        return ResponseEntity.noContent().build();
    }

    @Admin
    @GetMapping(GET_ROOM_STATISTICS)
    @Operation(summary = "получение статистики загруженности номеров")
    public ResponseEntity<GetRoomStatisticsApiResponse> getRoomStatistics(
            @ModelAttribute @Valid GetRoomStatisticsApiRequest request
    ) {
        return ResponseEntity.ok(getRoomStatisticsService.getRoomStatistics(request));
    }

    @PostMapping(RELEASE_ROOM)
    @Operation(summary = "освобождение резерва номера", security = @SecurityRequirement(name = INTERNAL_BASIC_AUTH))
    public ResponseEntity<Void> releaseRoom(
            @PathVariable("id") @Positive long id,
            @RequestBody @Valid ReleaseRoomApiRequest request
    ) {
        releaseRoomService.releaseRoom(id, request);

        return ResponseEntity.noContent().build();
    }

}
