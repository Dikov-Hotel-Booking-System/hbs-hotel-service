package ru.mephi.hbs.hotel.exception;

import org.springframework.http.HttpStatus;

public interface ErrorType {

    int getCode();
    HttpStatus getStatus();
    String getMessage();

}
