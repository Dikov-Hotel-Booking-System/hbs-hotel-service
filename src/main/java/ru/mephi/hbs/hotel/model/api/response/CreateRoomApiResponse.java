package ru.mephi.hbs.hotel.model.api.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

@Builder
public record CreateRoomApiResponse(

        @JsonProperty(value = "id", required = true)
        Long id,

        @JsonProperty(value = "hotel_id", required = true)
        Long hotelId,

        @JsonProperty(value = "number", required = true)
        String number

) {}
