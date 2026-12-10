package ru.mephi.hbs.hotel.controller;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.mephi.hbs.hotel.annotation.Admin;
import ru.mephi.hbs.hotel.model.api.request.CreateRoomApiRequest;
import ru.mephi.hbs.hotel.model.api.request.GetRoomStatisticsApiRequest;
import ru.mephi.hbs.hotel.model.api.response.CreateRoomApiResponse;
import ru.mephi.hbs.hotel.model.api.response.GetRoomStatisticsApiResponse;
import ru.mephi.hbs.hotel.service.CreateRoomService;
import ru.mephi.hbs.hotel.service.DeleteRoomService;
import ru.mephi.hbs.hotel.service.GetRoomStatisticsService;

import static lombok.AccessLevel.PRIVATE;
import static org.springframework.http.HttpStatus.CREATED;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = PRIVATE, makeFinal = true)
public class RoomController {

    public static final String BASE = "/api/rooms";
    public static final String GET_ROOM_STATISTICS = BASE + "/statistics";

    CreateRoomService createRoomService;
    DeleteRoomService deleteRoomService;
    GetRoomStatisticsService getRoomStatisticsService;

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

}
