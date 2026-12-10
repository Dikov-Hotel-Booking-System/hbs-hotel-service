package ru.mephi.hbs.hotel.service;

import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mephi.hbs.hotel.exception.BusinessLogicException;
import ru.mephi.hbs.hotel.repository.DeleteHotelRepository;

import static lombok.AccessLevel.PRIVATE;
import static org.springframework.transaction.annotation.Isolation.READ_COMMITTED;
import static ru.mephi.hbs.hotel.exception.BusinessErrorType.HOTEL_HAS_ROOMS;
import static ru.mephi.hbs.hotel.exception.BusinessErrorType.HOTEL_NOT_FOUND;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = PRIVATE, makeFinal = true)
public class DeleteHotelService {

    DeleteHotelRepository deleteHotelRepository;

    @Transactional(isolation = READ_COMMITTED)
    public void deleteHotel(long id) {
        if (!deleteHotelRepository.lockHotel(id)) {
            throw BusinessLogicException.of(HOTEL_NOT_FOUND);
        }

        if (!deleteHotelRepository.deleteHotel(id)) {
            throw BusinessLogicException.of(HOTEL_HAS_ROOMS);
        }
    }

}
