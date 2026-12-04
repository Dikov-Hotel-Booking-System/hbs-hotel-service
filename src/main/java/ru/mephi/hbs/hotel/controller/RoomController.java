package ru.mephi.hbs.hotel.controller;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import ru.mephi.hbs.hotel.annotation.Admin;
import ru.mephi.hbs.hotel.model.api.request.CreateRoomApiRequest;
import ru.mephi.hbs.hotel.model.api.response.CreateRoomApiResponse;
import ru.mephi.hbs.hotel.service.CreateRoomService;

import static lombok.AccessLevel.PRIVATE;
import static org.springframework.http.HttpStatus.CREATED;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = PRIVATE, makeFinal = true)
public class RoomController {

    public static final String CREATE_ROOM = "/api/rooms";

    CreateRoomService createRoomService;

    @Admin
    @PostMapping(CREATE_ROOM)
    @Operation(summary = "добавление номера в отель")
    public ResponseEntity<CreateRoomApiResponse> createRoom(@RequestBody @Valid CreateRoomApiRequest request) {
        return ResponseEntity.status(CREATED).body(createRoomService.createRoom(request));
    }

}
