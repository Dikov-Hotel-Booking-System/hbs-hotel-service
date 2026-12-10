package ru.mephi.hbs.hotel.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.mephi.hbs.hotel.exception.BusinessLogicException;
import ru.mephi.hbs.hotel.repository.DeleteRoomRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static ru.mephi.hbs.hotel.exception.BusinessErrorType.ROOM_HAS_RESERVATIONS;
import static ru.mephi.hbs.hotel.exception.BusinessErrorType.ROOM_NOT_FOUND;

@ExtendWith(MockitoExtension.class)
class DeleteRoomServiceTest {

    private static final long ROOM_ID = 1L;

    @Mock
    DeleteRoomRepository deleteRoomRepository;

    @InjectMocks
    DeleteRoomService deleteRoomService;

    @Test
    @DisplayName("Метод удаляет номер без резервов после блокировки его строки")
    void deleteRoom_shouldDeleteRoomWithoutReservations() {
        when(deleteRoomRepository.lockRoom(ROOM_ID)).thenReturn(true);
        when(deleteRoomRepository.deleteRoom(ROOM_ID)).thenReturn(true);

        deleteRoomService.deleteRoom(ROOM_ID);

        InOrder order = inOrder(deleteRoomRepository);
        order.verify(deleteRoomRepository).lockRoom(ROOM_ID);
        order.verify(deleteRoomRepository).deleteRoom(ROOM_ID);
    }

    @Test
    @DisplayName("Метод сообщает об отсутствии номера")
    void deleteRoom_shouldRejectMissingRoom() {
        when(deleteRoomRepository.lockRoom(ROOM_ID)).thenReturn(false);

        BusinessLogicException exception = assertThrows(BusinessLogicException.class,
                () -> deleteRoomService.deleteRoom(ROOM_ID));

        assertEquals(ROOM_NOT_FOUND, exception.getErrorType());
        verify(deleteRoomRepository).lockRoom(ROOM_ID);
        verifyNoMoreInteractions(deleteRoomRepository);
    }

    @Test
    @DisplayName("Метод отклоняет удаление номера с резервами")
    void deleteRoom_shouldRejectRoomWithReservations() {
        when(deleteRoomRepository.lockRoom(ROOM_ID)).thenReturn(true);
        when(deleteRoomRepository.deleteRoom(ROOM_ID)).thenReturn(false);

        BusinessLogicException exception = assertThrows(BusinessLogicException.class,
                () -> deleteRoomService.deleteRoom(ROOM_ID));

        assertEquals(ROOM_HAS_RESERVATIONS, exception.getErrorType());
    }

}
