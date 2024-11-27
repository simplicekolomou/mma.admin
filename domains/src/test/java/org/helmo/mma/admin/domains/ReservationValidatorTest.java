package org.helmo.mma.admin.domains;

import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.exceptions.NotFoundRoomException;
import org.helmo.mma.admin.domains.exceptions.NotFoundUserException;
import org.helmo.mma.admin.domains.exceptions.OccupiedException;
import org.helmo.mma.admin.domains.exceptions.OutOfCapacityException;
import org.helmo.mma.admin.domains.ports.IMyCalendar;
import org.helmo.mma.admin.domains.entities.User;
import org.helmo.mma.admin.domains.ports.IReservationDto;
import org.helmo.mma.admin.domains.ports.ICalendarRepository;
import org.helmo.mma.admin.domains.ports.UserAndRoomDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReservationValidatorTest {
    @Mock
    private UserAndRoomDao<Room> roomsMock;
    @Mock
    private UserAndRoomDao<User> usersMock;
    @Mock
    private ICalendarRepository calendarRepoMock;
    @Mock
    private IMyCalendar calendarMock;
    @Mock
    private IReservationDto mapperMock;

    private ReservationValidator request;
    @Mock

    private User user;
    @Mock
    private Room room;
    @Mock
    Reservation event;
    private Reservation reservation;

    @BeforeEach
    void setUp() {
        roomsMock = mock(UserAndRoomDao.class);
        usersMock = mock(UserAndRoomDao.class);
        calendarRepoMock = mock(ICalendarRepository.class);
        calendarMock = mock(IMyCalendar.class);
        mapperMock = mock(IReservationDto.class);
        request = new ReservationValidator(calendarMock, roomsMock, usersMock, calendarRepoMock, mapperMock);
        user = mock(User.class);
        room = mock(Room.class);
        event = mock(Reservation.class);
        reservation = new Reservation("LB1", "A12345", LocalDate.now(),  new Slot(LocalTime.of(9, 0), LocalTime.of(10, 0)), "", 6);
    }

    @Test
    void should_throw_NotFoundUserException_when_user_not_found() {
        when(usersMock.getAll()).thenReturn(Collections.emptyList());

        assertThrows(NotFoundUserException.class, () -> {
            request.isValidReservation(reservation);
        }, "Matricule inconnu");
    }

    @Test
    void should_throw_NotFoundRoomException_when_room_not_found() {
        when(usersMock.getById("A12345")).thenReturn(user);
        when(roomsMock.getById("LB1")).thenReturn(null);

        assertThrows(NotFoundRoomException.class, () -> {
            request.isValidReservation(reservation);
        }, "Salle inconnue");
    }

    @Test
    void should_throw_OutOfCapacityException_when_room_capacity_is_unsufficient() {
        when(usersMock.getById("A12345")).thenReturn(user);
        when(roomsMock.getById("LB1")).thenReturn(room);
        when(room.capacity()).thenReturn(5);

        assertThrows(OutOfCapacityException.class, () -> {
            request.isValidReservation(reservation);
        }, "Capacité insuffisante");
    }

    @Test
    void should_throw_OccupiedException_when_room_is_occupied() {
        when(usersMock.getById("A12345")).thenReturn(user);
        when(roomsMock.getById("LB1")).thenReturn(room);
        when(room.capacity()).thenReturn(15);

        // Simuler une salle occupée pour la période demandée
        when(calendarMock.buildCalendar(reservation.date(), roomsMock.getAll())).thenReturn(Collections.singletonMap("LB1", Map.of(
                new Slot(LocalTime.of(9, 0), LocalTime.of(10, 0)), false
        )));
        assertThrows(OccupiedException.class, () -> {
            request.isValidReservation(reservation);
        }, "Crénau déjà occupé");
    }

    @Test
    void should_return_true_when_reservation_is_valid() throws OccupiedException, OutOfCapacityException, NotFoundUserException, NotFoundRoomException {
        when(usersMock.getById("A12345")).thenReturn(user);
        when(roomsMock.getById("LB1")).thenReturn(room);
        when(room.capacity()).thenReturn(15);
        when(calendarMock.buildCalendar(reservation.date(), roomsMock.getAll())).thenReturn(Collections.singletonMap("LB1", Map.of(
                new Slot(LocalTime.of(10, 0), LocalTime.of(11, 0)), true
        )));

        assertTrue(request.isValidReservation(reservation));
    }

    @Test
    void should_add_reservation_when_reservation_is_valid() throws OccupiedException, NotFoundUserException, NotFoundRoomException, OutOfCapacityException {
        when(usersMock.getById("A12345")).thenReturn(user);
        when(roomsMock.getById("LB1")).thenReturn(room);
        when(room.capacity()).thenReturn(15);
        when(calendarMock.buildCalendar(reservation.date(), roomsMock.getAll())).thenReturn(Collections.singletonMap("LB1", Map.of(
                new Slot(LocalTime.of(10, 0), LocalTime.of(11, 0)), true
        )));

        request.addReservation(reservation, Collections.emptySet());

        verify(calendarRepoMock).addReservationAndServices(reservation, Collections.emptySet());
    }
}