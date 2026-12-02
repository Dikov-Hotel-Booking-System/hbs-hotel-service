package ru.mephi.hbs.hotel.model.api.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record CreateHotelApiRequest(

        @NotBlank(message = "укажите название отеля")
        @Size(max = 255, message = "название отеля не может быть длиннее {max} символов")
        String name,

        @NotBlank(message = "укажите адрес отеля")
        @Size(max = 255, message = "адрес отеля не может быть длиннее {max} символов")
        String address

) {}
