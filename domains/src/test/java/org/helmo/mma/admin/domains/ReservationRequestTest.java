package org.helmo.mma.admin.domains;

import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.exceptions.NotFoundRoomException;
import org.helmo.mma.admin.domains.exceptions.NotFoundUserException;
import org.helmo.mma.admin.domains.services.ICalendar;
import org.helmo.mma.admin.domains.entities.User;
import org.helmo.mma.admin.domains.services.IEventDTO;
import org.helmo.mma.admin.domains.services.ICalendarRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.time.LocalTime;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReservationRequestTest {
    // Création de mocks nécessaires
    @Mock
    private AllRooms roomsMock;
    @Mock
    private AllUsers usersMock;
    @Mock
    private ICalendarRepository calendarRepoMock;
    @Mock
    private ICalendar calendarMock;
    @Mock
    private IEventDTO mapperMock;

    private ReservationRequest request;
    @Mock

    private User user;
    @Mock
    private Room room;
    @Mock
    private Reservation reservation;

    @BeforeEach
    void setUp() {
        roomsMock = mock(AllRooms.class);
        usersMock = mock(AllUsers.class);
        calendarRepoMock = mock(ICalendarRepository.class);
        calendarMock = mock(ICalendar.class);
        mapperMock = mock(IEventDTO.class);
        request = new ReservationRequest(calendarMock, roomsMock, usersMock, calendarRepoMock, mapperMock);
        user = mock(User.class);
        room = mock(Room.class);
        reservation = mock(Reservation.class);
    }

    @Test
    void testIsValidReservation_UserDoesNotExist() {
        when(usersMock.getUsers()).thenReturn(Collections.emptyList());

        assertThrows(NotFoundUserException.class, () -> {
            request.isValidReservation(reservation);
        }, "Matricule inconnu");
    }

    @Test
    void testIsValidReservation_RoomDoesNotExist() {
        when(user.matricule()).thenReturn("A12345");
        when(usersMock.getUsers()).thenReturn(Collections.singletonList(user));
        when(roomsMock.getRooms()).thenReturn(Collections.emptyList());

        assertThrows(NotFoundRoomException.class, () -> {
            request.isValidReservation(reservation);
        }, "Salle inconnue");
    }


}