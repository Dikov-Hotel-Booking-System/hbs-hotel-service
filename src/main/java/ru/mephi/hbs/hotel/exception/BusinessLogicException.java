package ru.mephi.hbs.hotel.exception;

import jakarta.annotation.Nonnull;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import static lombok.AccessLevel.PRIVATE;

@Getter
@FieldDefaults(level = PRIVATE, makeFinal = true)
public class BusinessLogicException extends RuntimeException {

    BusinessErrorType errorType;

    private BusinessLogicException(@Nonnull BusinessErrorType errorType) {
        super(errorType.getMessage());
        this.errorType = errorType;
    }

    @Nonnull
    public static BusinessLogicException of(@Nonnull BusinessErrorType errorType) {
        return new BusinessLogicException(errorType);
    }

}
