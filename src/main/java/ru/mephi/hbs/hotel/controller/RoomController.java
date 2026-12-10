package ru.mephi.hbs.hotel.controller;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.mephi.hbs.hotel.annotation.Admin;
import ru.mephi.hbs.hotel.model.api.request.CreateRoomApiRequest;
import ru.mephi.hbs.hotel.model.api.response.CreateRoomApiResponse;
import ru.mephi.hbs.hotel.service.CreateRoomService;
import ru.mephi.hbs.hotel.service.DeleteRoomService;

import static lombok.AccessLevel.PRIVATE;
import static org.springframework.http.HttpStatus.CREATED;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = PRIVATE, makeFinal = true)
public class RoomController {

    public static final String BASE = "/api/rooms";

    CreateRoomService createRoomService;
    DeleteRoomService deleteRoomService;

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

}
