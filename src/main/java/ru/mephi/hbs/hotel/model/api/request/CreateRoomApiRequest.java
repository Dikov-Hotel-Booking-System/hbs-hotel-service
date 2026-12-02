package ru.mephi.hbs.hotel.model.api.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record CreateRoomApiRequest(

        @JsonProperty("hotel_id")
        @NotNull(message = "укажите идентификатор отеля")
        @Positive(message = "идентификатор отеля должен быть положительным")
        Long hotelId,

        @NotBlank(message = "укажите обозначение номера")
        @Size(max = 50, message = "обозначение номера не может быть длиннее {max} символов")
        String number

) {}
