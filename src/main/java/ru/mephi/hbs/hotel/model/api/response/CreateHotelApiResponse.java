package ru.mephi.hbs.hotel.model.api.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

@Builder
public record CreateHotelApiResponse(

        @JsonProperty(value = "id", required = true)
        Long id,

        @JsonProperty(value = "name", required = true)
        String name,

        @JsonProperty(value = "address", required = true)
        String address

) {}
