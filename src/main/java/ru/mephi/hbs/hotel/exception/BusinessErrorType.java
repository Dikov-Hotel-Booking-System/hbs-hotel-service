package ru.mephi.hbs.hotel.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;

import static lombok.AccessLevel.PRIVATE;
import static org.springframework.http.HttpStatus.CONFLICT;

@Getter
@RequiredArgsConstructor
@FieldDefaults(level = PRIVATE, makeFinal = true)
public enum BusinessErrorType implements ErrorType {

    HOTEL_ADDRESS_ALREADY_EXISTS(1001, CONFLICT, "отель с таким адресом уже существует"),
    ;

    int code;
    HttpStatus status;
    String message;

}
