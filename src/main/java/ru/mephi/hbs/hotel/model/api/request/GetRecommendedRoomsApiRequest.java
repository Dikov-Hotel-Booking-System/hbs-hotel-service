package ru.mephi.hbs.hotel.model.api.request;

import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.BindParam;

import java.time.LocalDate;

import static org.springframework.format.annotation.DateTimeFormat.ISO.DATE;

@Builder
@ParameterObject
public record GetRecommendedRoomsApiRequest(

        @NotNull
        @BindParam("start_date")
        @Parameter(name = "start_date")
        @DateTimeFormat(iso = DATE)
        LocalDate startDate,

        @NotNull
        @BindParam("end_date")
        @Parameter(name = "end_date")
        @DateTimeFormat(iso = DATE)
        LocalDate endDate,

        @Min(value = 0, message = "номер страницы не может быть меньше {value}")
        Integer page,

        @Min(value = 1, message = "размер страницы не может быть меньше {value}")
        @Max(value = 100, message = "размер страницы не может быть больше {value}")
        Integer size

) {}
