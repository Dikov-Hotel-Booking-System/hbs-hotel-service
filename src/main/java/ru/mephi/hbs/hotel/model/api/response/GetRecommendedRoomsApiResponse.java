package ru.mephi.hbs.hotel.model.api.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

import java.util.List;

@Builder
public record GetRecommendedRoomsApiResponse(

        @JsonProperty(value = "page", required = true)
        Integer page,

        @JsonProperty(value = "size", required = true)
        Integer size,

        @JsonProperty(value = "total_elements", required = true)
        Long totalElements,

        @JsonProperty(value = "total_pages", required = true)
        Long totalPages,

        @JsonProperty(value = "rooms", required = true)
        List<RecommendedRoomItemApiResponse> rooms

) {

    @Builder
    public record RecommendedRoomItemApiResponse(

            @JsonProperty(value = "id", required = true)
            Long id,

            @JsonProperty(value = "hotel_id", required = true)
            Long hotelId,

            @JsonProperty(value = "number", required = true)
            String number

    ) {}

}
