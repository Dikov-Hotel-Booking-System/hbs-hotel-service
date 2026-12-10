package ru.mephi.hbs.hotel.exception;

import jakarta.annotation.Nonnull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import ru.mephi.hbs.hotel.model.api.response.ErrorApiResponse;
import ru.mephi.hbs.hotel.model.api.response.ValidationErrorApiResponse;

import java.util.List;

import static ru.mephi.hbs.hotel.exception.SystemErrorType.INTERNAL_ERROR;
import static ru.mephi.hbs.hotel.exception.SystemErrorType.VALIDATION_ERROR;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessLogicException.class)
    public ResponseEntity<ErrorApiResponse> handleBusinessLogicException(@Nonnull BusinessLogicException exception) {
        BusinessErrorType errorType = exception.getErrorType();
        return buildErrorResponse(errorType.getStatus(), errorType.getCode(), errorType.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public void handleAccessDeniedException(@Nonnull AccessDeniedException exception) {
        throw exception;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorApiResponse> handleMethodArgumentNotValidException(
            @Nonnull MethodArgumentNotValidException exception
    ) {
        List<ValidationErrorApiResponse.FieldErrorItemApiResponse> fieldErrors = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(GlobalExceptionHandler::mapToFieldErrorResponse)
                .toList();

        return buildValidationErrorResponse(fieldErrors);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MissingServletRequestParameterException.class})
    public ResponseEntity<ValidationErrorApiResponse> handleInvalidRequestException() {
        return buildValidationErrorResponse(List.of());
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<?> handleHandlerMethodValidationException(
            @Nonnull HandlerMethodValidationException exception
    ) {
        if (exception.isForReturnValue()) {
            return handleException(exception);
        }

        List<ValidationErrorApiResponse.FieldErrorItemApiResponse> fieldErrors = exception
                .getParameterValidationResults()
                .stream()
                .flatMap(result -> result.getResolvableErrors().stream()
                        .map(error -> ValidationErrorApiResponse.FieldErrorItemApiResponse.builder()
                                .field(result.getMethodParameter().getParameterName())
                                .message(error.getDefaultMessage())
                                .build()
                        )
                )
                .toList();
        return buildValidationErrorResponse(fieldErrors);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ValidationErrorApiResponse> handleMethodArgumentTypeMismatchException(
            @Nonnull MethodArgumentTypeMismatchException exception
    ) {
        ValidationErrorApiResponse.FieldErrorItemApiResponse fieldError =
                ValidationErrorApiResponse.FieldErrorItemApiResponse.builder()
                        .field(toSnakeCase(exception.getName()))
                        .message("недопустимое значение")
                        .build();
        return buildValidationErrorResponse(List.of(fieldError));
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<Void> handleHttpMediaTypeNotSupportedException(
            @Nonnull HttpMediaTypeNotSupportedException exception
    ) {
        return ResponseEntity.status(exception.getStatusCode())
                .headers(exception.getHeaders())
                .build();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorApiResponse> handleException(@Nonnull Exception exception) {
        log.error("Неожиданная ошибка", exception);

        return buildErrorResponse(INTERNAL_ERROR.getStatus(), INTERNAL_ERROR.getCode(), INTERNAL_ERROR.getMessage());
    }

    @Nonnull
    private static ResponseEntity<ValidationErrorApiResponse> buildValidationErrorResponse(
            @Nonnull List<ValidationErrorApiResponse.FieldErrorItemApiResponse> fieldErrors
    ) {
        return ResponseEntity.status(VALIDATION_ERROR.getStatus())
                .body(ValidationErrorApiResponse.builder()
                        .errorCode(VALIDATION_ERROR.getCode())
                        .message(VALIDATION_ERROR.getMessage())
                        .fieldErrors(fieldErrors)
                        .build()
                );
    }

    @Nonnull
    private static ValidationErrorApiResponse.FieldErrorItemApiResponse mapToFieldErrorResponse(
            @Nonnull FieldError fieldError
    ) {
        return ValidationErrorApiResponse.FieldErrorItemApiResponse.builder()
                .field(toSnakeCase(fieldError.getField()))
                .message(fieldError.getDefaultMessage())
                .build();
    }

    @Nonnull
    private static ResponseEntity<ErrorApiResponse> buildErrorResponse(
            @Nonnull HttpStatus status,
            int code,
            @Nonnull String message
    ) {
        return ResponseEntity.status(status)
                .body(ErrorApiResponse.builder()
                        .errorCode(code)
                        .message(message)
                        .build()
                );
    }

    @Nonnull
    private static String toSnakeCase(@Nonnull String value) {
        return value.replaceAll("([a-z])([A-Z])", "$1_$2")
                .toLowerCase();
    }

}
