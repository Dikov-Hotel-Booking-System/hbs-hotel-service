package ru.mephi.hbs.hotel.model.api.request;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateRoomApiRequestTest {

    private static final long HOTEL_ID = 1L;
    private static final String HOTEL_ID_FIELD = "hotelId";
    private static final String NUMBER = "number";
    private static final int MAX_LENGTH = 50;

    private static final ValidatorFactory VALIDATOR_FACTORY = Validation.buildDefaultValidatorFactory();
    private static final Validator VALIDATOR = VALIDATOR_FACTORY.getValidator();

    @AfterAll
    static void closeValidatorFactory() {
        VALIDATOR_FACTORY.close();
    }

    @ParameterizedTest
    @ValueSource(ints = {1, MAX_LENGTH})
    @DisplayName("Обозначение номера допустимой длины проходит валидацию")
    void validLength_shouldPassValidation(int length) {
        CreateRoomApiRequest request = buildRequest(HOTEL_ID, "n".repeat(length));

        assertTrue(VALIDATOR.validate(request).isEmpty());
    }

    @ParameterizedTest
    @MethodSource("invalidRequests")
    @DisplayName("Некорректный запрос даёт ошибку в ожидаемом поле")
    void invalidField_shouldFailValidation(CreateRoomApiRequest request, String expectedField) {
        Set<ConstraintViolation<CreateRoomApiRequest>> violations = VALIDATOR.validate(request);

        assertEquals(1, violations.size());
        assertEquals(expectedField, violations.iterator().next().getPropertyPath().toString());
    }

    private static Stream<Arguments> invalidRequests() {
        String tooLong = "n".repeat(MAX_LENGTH + 1);

        return Stream.of(
                Arguments.of(buildRequest(null, NUMBER), HOTEL_ID_FIELD),
                Arguments.of(buildRequest(0L, NUMBER), HOTEL_ID_FIELD),
                Arguments.of(buildRequest(-1L, NUMBER), HOTEL_ID_FIELD),
                Arguments.of(buildRequest(HOTEL_ID, null), NUMBER),
                Arguments.of(buildRequest(HOTEL_ID, ""), NUMBER),
                Arguments.of(buildRequest(HOTEL_ID, " "), NUMBER),
                Arguments.of(buildRequest(HOTEL_ID, tooLong), NUMBER)
        );
    }

    private static CreateRoomApiRequest buildRequest(Long hotelId, String number) {
        return CreateRoomApiRequest.builder()
                .hotelId(hotelId)
                .number(number)
                .build();
    }

}
