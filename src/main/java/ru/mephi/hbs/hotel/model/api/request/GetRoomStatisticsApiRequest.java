package ru.mephi.hbs.hotel.model.api.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Builder;
import org.springdoc.core.annotations.ParameterObject;

@Builder
@ParameterObject
public record GetRoomStatisticsApiRequest(

        @Min(value = 0, message = "номер страницы не может быть меньше {value}")
        Integer page,

        @Min(value = 1, message = "размер страницы не может быть меньше {value}")
        @Max(value = 100, message = "размер страницы не может быть больше {value}")
        Integer size

) {}
