package ru.mephi.hbs.hotel.model.api.request;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GetRecommendedRoomsApiRequestTest {

    private static final ValidatorFactory VALIDATOR_FACTORY = Validation.buildDefaultValidatorFactory();
    private static final Validator VALIDATOR = VALIDATOR_FACTORY.getValidator();
    private static final String START_DATE = "2026-12-05";
    private static final String END_DATE = "2026-12-06";

    @AfterAll
    static void closeValidatorFactory() {
        VALIDATOR_FACTORY.close();
    }

    @ParameterizedTest
    @CsvSource({
            ", " + END_DATE + ", 0, 20, startDate",
            START_DATE + ", , 0, 20, endDate",
            START_DATE + ", " + END_DATE + ", -1, 20, page",
            START_DATE + ", " + END_DATE + ", 0, 0, size",
            START_DATE + ", " + END_DATE + ", 0, 101, size",
    })
    @DisplayName("Невалидный запрос даёт ошибку на ожидаемом поле")
    void rejectsInvalidRequest(LocalDate startDate, LocalDate endDate, Integer page, Integer size, String field) {
        GetRecommendedRoomsApiRequest request = GetRecommendedRoomsApiRequest.builder()
                .startDate(startDate)
                .endDate(endDate)
                .page(page)
                .size(size)
                .build();

        Set<ConstraintViolation<GetRecommendedRoomsApiRequest>> violations = VALIDATOR.validate(request);

        assertEquals(1, violations.size());
        assertEquals(field, violations.iterator().next().getPropertyPath().toString());
    }

    @ParameterizedTest
    @CsvSource({",", "0, 1", "0, 100"})
    @DisplayName("Размер страницы можно пропустить или указать в допустимых пределах")
    void acceptsValidPagination(Integer page, Integer size) {
        GetRecommendedRoomsApiRequest request = GetRecommendedRoomsApiRequest.builder()
                .startDate(LocalDate.parse(START_DATE))
                .endDate(LocalDate.parse(END_DATE))
                .page(page)
                .size(size)
                .build();

        assertTrue(VALIDATOR.validate(request).isEmpty());
    }

}
