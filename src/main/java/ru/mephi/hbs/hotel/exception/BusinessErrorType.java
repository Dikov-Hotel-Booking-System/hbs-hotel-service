package ru.mephi.hbs.hotel.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;

import static lombok.AccessLevel.PRIVATE;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Getter
@RequiredArgsConstructor
@FieldDefaults(level = PRIVATE, makeFinal = true)
public enum BusinessErrorType {

    HOTEL_ADDRESS_ALREADY_EXISTS(1001, CONFLICT, "отель с таким адресом уже существует"),
    HOTEL_NOT_FOUND(1003, NOT_FOUND, "отель не найден"),
    ROOM_NUMBER_ALREADY_EXISTS(1004, CONFLICT, "номер с таким обозначением уже есть в отеле"),
    ROOM_NOT_FOUND(1009, NOT_FOUND, "номер не найден"),
    ROOM_HAS_RESERVATIONS(1010, CONFLICT, "нельзя удалить номер с резервами"),
    HOTEL_HAS_ROOMS(1011, CONFLICT, "нельзя удалить отель с номерами"),
    INVALID_STAY_DATES(1012, BAD_REQUEST, "дата выезда должна быть позже даты заезда"),
    ;

    int code;
    HttpStatus status;
    String message;

}
