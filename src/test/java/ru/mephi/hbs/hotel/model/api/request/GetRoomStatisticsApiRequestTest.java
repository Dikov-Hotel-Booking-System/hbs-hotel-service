package ru.mephi.hbs.hotel.model.api.request;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GetRoomStatisticsApiRequestTest {

    private static final ValidatorFactory VALIDATOR_FACTORY = Validation.buildDefaultValidatorFactory();
    private static final Validator VALIDATOR = VALIDATOR_FACTORY.getValidator();

    @AfterAll
    static void closeValidatorFactory() {
        VALIDATOR_FACTORY.close();
    }

    @ParameterizedTest
    @CsvSource({
            "-1, 1, page",
            "0, 0, size",
            "0, 101, size",
    })
    @DisplayName("Невалидные параметры дают ошибку на ожидаемом поле")
    void rejectsInvalidPagination(Integer page, Integer size, String field) {
        GetRoomStatisticsApiRequest request = GetRoomStatisticsApiRequest.builder()
                .page(page)
                .size(size)
                .build();

        Set<ConstraintViolation<GetRoomStatisticsApiRequest>> violations = VALIDATOR.validate(request);

        assertEquals(1, violations.size());
        assertEquals(field, violations.iterator().next().getPropertyPath().toString());
    }

    @ParameterizedTest
    @CsvSource({",", "0, 1", "0, 100"})
    @DisplayName("Параметры можно пропустить или указать в пределах допустимых значений")
    void acceptsValidPagination(Integer page, Integer size) {
        GetRoomStatisticsApiRequest request = GetRoomStatisticsApiRequest.builder()
                .page(page)
                .size(size)
                .build();

        assertTrue(VALIDATOR.validate(request).isEmpty());
    }

}
