package ru.mephi.hbs.hotel.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.mephi.hbs.hotel.exception.BusinessLogicException;
import ru.mephi.hbs.hotel.repository.DeleteHotelRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static ru.mephi.hbs.hotel.exception.BusinessErrorType.HOTEL_HAS_ROOMS;
import static ru.mephi.hbs.hotel.exception.BusinessErrorType.HOTEL_NOT_FOUND;

@ExtendWith(MockitoExtension.class)
class DeleteHotelServiceTest {

    private static final long HOTEL_ID = 1L;

    @Mock
    DeleteHotelRepository deleteHotelRepository;

    @InjectMocks
    DeleteHotelService deleteHotelService;

    @Test
    @DisplayName("Метод удаляет отель без номеров после блокировки его строки")
    void deleteHotel_shouldDeleteHotelWithoutRooms() {
        when(deleteHotelRepository.lockHotel(HOTEL_ID)).thenReturn(true);
        when(deleteHotelRepository.deleteHotel(HOTEL_ID)).thenReturn(true);

        deleteHotelService.deleteHotel(HOTEL_ID);

        InOrder order = inOrder(deleteHotelRepository);
        order.verify(deleteHotelRepository).lockHotel(HOTEL_ID);
        order.verify(deleteHotelRepository).deleteHotel(HOTEL_ID);
    }

    @Test
    @DisplayName("Метод сообщает об отсутствии отеля")
    void deleteHotel_shouldRejectMissingHotel() {
        when(deleteHotelRepository.lockHotel(HOTEL_ID)).thenReturn(false);

        BusinessLogicException exception = assertThrows(BusinessLogicException.class,
                () -> deleteHotelService.deleteHotel(HOTEL_ID));

        assertEquals(HOTEL_NOT_FOUND, exception.getErrorType());
        verify(deleteHotelRepository).lockHotel(HOTEL_ID);
        verifyNoMoreInteractions(deleteHotelRepository);
    }

    @Test
    @DisplayName("Метод отклоняет удаление отеля с номерами")
    void deleteHotel_shouldRejectHotelWithRooms() {
        when(deleteHotelRepository.lockHotel(HOTEL_ID)).thenReturn(true);
        when(deleteHotelRepository.deleteHotel(HOTEL_ID)).thenReturn(false);

        BusinessLogicException exception = assertThrows(BusinessLogicException.class,
                () -> deleteHotelService.deleteHotel(HOTEL_ID));

        assertEquals(HOTEL_HAS_ROOMS, exception.getErrorType());
    }

}
