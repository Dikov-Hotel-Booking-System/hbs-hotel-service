package ru.mephi.hbs.hotel.repository;

import jakarta.annotation.Nonnull;
import ru.mephi.hbs.hotel.model.sql.request.ReleaseRoomSqlRequest;

public interface ReleaseRoomRepository {

    void releaseRoom(@Nonnull ReleaseRoomSqlRequest request);

}
