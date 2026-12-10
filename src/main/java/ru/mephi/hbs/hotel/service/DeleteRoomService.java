package ru.mephi.hbs.hotel.service;

import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mephi.hbs.hotel.exception.BusinessLogicException;
import ru.mephi.hbs.hotel.repository.DeleteRoomRepository;

import static lombok.AccessLevel.PRIVATE;
import static org.springframework.transaction.annotation.Isolation.READ_COMMITTED;
import static ru.mephi.hbs.hotel.exception.BusinessErrorType.ROOM_HAS_RESERVATIONS;
import static ru.mephi.hbs.hotel.exception.BusinessErrorType.ROOM_NOT_FOUND;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = PRIVATE, makeFinal = true)
public class DeleteRoomService {

    DeleteRoomRepository deleteRoomRepository;

    @Transactional(isolation = READ_COMMITTED)
    public void deleteRoom(long id) {
        if (!deleteRoomRepository.lockRoom(id)) {
            throw BusinessLogicException.of(ROOM_NOT_FOUND);
        }

        if (!deleteRoomRepository.deleteRoom(id)) {
            throw BusinessLogicException.of(ROOM_HAS_RESERVATIONS);
        }
    }

}
