package ru.mephi.hbs.hotel.model.api.request;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.jspecify.annotations.NonNull;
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

class CreateHotelApiRequestTest {

    private static final String NAME = "name";
    private static final String ADDRESS = "address";
    private static final String BLANK = " ";
    private static final int MAX_LENGTH = 255;

    private static final ValidatorFactory VALIDATOR_FACTORY = Validation.buildDefaultValidatorFactory();
    private static final Validator VALIDATOR = VALIDATOR_FACTORY.getValidator();

    @AfterAll
    static void closeValidatorFactory() {
        VALIDATOR_FACTORY.close();
    }

    @ParameterizedTest
    @ValueSource(ints = {1, MAX_LENGTH})
    @DisplayName("Название и адрес допустимой длины проходят валидацию")
    void validLength_shouldPassValidation(int length) {
        CreateHotelApiRequest request = buildRequest("n".repeat(length), "a".repeat(length));

        assertTrue(VALIDATOR.validate(request).isEmpty());
    }

    @ParameterizedTest
    @MethodSource("invalidRequests")
    @DisplayName("Некорректные название и адрес дают ошибку в ожидаемом поле")
    void invalidField_shouldFailValidation(CreateHotelApiRequest request, String expectedField) {
        Set<ConstraintViolation<CreateHotelApiRequest>> violations = VALIDATOR.validate(request);

        assertEquals(1, violations.size());
        assertEquals(expectedField, violations.iterator().next().getPropertyPath().toString());
    }

    private static @NonNull Stream<Arguments> invalidRequests() {
        String tooLong = "a".repeat(MAX_LENGTH + 1);

        return Stream.of(
                Arguments.of(buildRequest(null, ADDRESS), NAME),
                Arguments.of(buildRequest("", ADDRESS), NAME),
                Arguments.of(buildRequest(BLANK, ADDRESS), NAME),
                Arguments.of(buildRequest(tooLong, ADDRESS), NAME),
                Arguments.of(buildRequest(NAME, null), ADDRESS),
                Arguments.of(buildRequest(NAME, ""), ADDRESS),
                Arguments.of(buildRequest(NAME, BLANK), ADDRESS),
                Arguments.of(buildRequest(NAME, tooLong), ADDRESS)
        );
    }

    private static CreateHotelApiRequest buildRequest(String name, String address) {
        return CreateHotelApiRequest.builder()
                .name(name)
                .address(address)
                .build();
    }

}
