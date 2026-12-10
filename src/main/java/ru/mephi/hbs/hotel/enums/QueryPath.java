package ru.mephi.hbs.hotel.enums;

import jakarta.annotation.Nonnull;
import lombok.experimental.FieldDefaults;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;

import static java.nio.charset.StandardCharsets.UTF_8;
import static lombok.AccessLevel.PRIVATE;

@FieldDefaults(level = PRIVATE, makeFinal = true)
public enum QueryPath {

    GET_HOTELS("queries/get_hotels/get_hotels.sql"),
    COUNT_HOTELS("queries/get_hotels/count_hotels.sql"),
    CREATE_HOTEL("queries/create_hotel/create_hotel.sql"),
    LOCK_HOTEL("queries/create_room/lock_hotel.sql"),
    CREATE_ROOM("queries/create_room/create_room.sql"),
    LOCK_ROOM_FOR_DELETE("queries/delete_room/lock_room.sql"),
    DELETE_ROOM("queries/delete_room/delete_room.sql"),
    LOCK_HOTEL_FOR_DELETE("queries/delete_hotel/lock_hotel.sql"),
    DELETE_HOTEL("queries/delete_hotel/delete_hotel.sql"),
    GET_ROOM_STATISTICS("queries/get_room_statistics/get_room_statistics.sql"),
    COUNT_ROOMS("queries/get_room_statistics/count_rooms.sql"),
    GET_AVAILABLE_ROOMS("queries/get_available_rooms/get_available_rooms.sql"),
    COUNT_AVAILABLE_ROOMS("queries/get_available_rooms/count_available_rooms.sql"),
    GET_RECOMMENDED_ROOMS("queries/get_recommended_rooms/get_recommended_rooms.sql"),
    COUNT_RECOMMENDED_ROOMS("queries/get_recommended_rooms/count_recommended_rooms.sql"),
    RELEASE_ROOM("queries/release_room/release_room.sql"),
    ;

    @Nonnull
    String sql;

    QueryPath(@Nonnull String path) {
        this.sql = readSql(path);
    }

    public String sql() {
        return sql;
    }

    @Nonnull
    private static String readSql(@Nonnull String path) {
        ClassPathResource resource = new ClassPathResource(path);
        try {
            return resource.getContentAsString(UTF_8);
        } catch (IOException exception) {
            throw new IllegalStateException("не удалось прочитать файл SQL " + path, exception);
        }
    }

}
