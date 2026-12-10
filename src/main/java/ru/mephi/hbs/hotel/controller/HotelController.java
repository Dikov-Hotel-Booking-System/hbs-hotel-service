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
import ru.mephi.hbs.hotel.model.api.request.CreateHotelApiRequest;
import ru.mephi.hbs.hotel.model.api.request.GetHotelsApiRequest;
import ru.mephi.hbs.hotel.model.api.response.CreateHotelApiResponse;
import ru.mephi.hbs.hotel.model.api.response.GetHotelsApiResponse;
import ru.mephi.hbs.hotel.service.CreateHotelService;
import ru.mephi.hbs.hotel.service.DeleteHotelService;
import ru.mephi.hbs.hotel.service.GetHotelsService;

import static lombok.AccessLevel.PRIVATE;
import static org.springframework.http.HttpStatus.CREATED;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = PRIVATE, makeFinal = true)
public class HotelController {

    public static final String BASE = "/api/hotels";

    GetHotelsService getHotelsService;
    CreateHotelService createHotelService;
    DeleteHotelService deleteHotelService;

    @GetMapping(BASE)
    @Operation(summary = "получение страницы отелей")
    public ResponseEntity<GetHotelsApiResponse> getHotels(@ModelAttribute @Valid GetHotelsApiRequest request) {
        return ResponseEntity.ok(getHotelsService.getHotels(request));
    }

    @Admin
    @PostMapping(BASE)
    @Operation(summary = "добавление отеля")
    public ResponseEntity<CreateHotelApiResponse> createHotel(@RequestBody @Valid CreateHotelApiRequest request) {
        return ResponseEntity.status(CREATED).body(createHotelService.createHotel(request));
    }

    @Admin
    @DeleteMapping(BASE)
    @Operation(summary = "удаление отеля")
    public ResponseEntity<Void> deleteHotel(@RequestParam("id") @Positive long id) {
        deleteHotelService.deleteHotel(id);

        return ResponseEntity.noContent().build();
    }

}
