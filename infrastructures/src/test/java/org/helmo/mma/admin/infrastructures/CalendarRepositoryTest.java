package org.helmo.mma.admin.infrastructures;

import org.helmo.mma.admin.domains.Slot;
import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;
import org.helmo.mma.admin.infrastructures.filestorage.CalendarRepository;
import org.helmo.mma.admin.infrastructures.filestorage.ReservationManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CalendarRepositoryTest {
    @Mock
    private ReservationManager reservationManager;
    private CalendarRepository calendarRepository;
    private Reservation reservation;
    private LocalDate date;
    private String calendarFile = "src/test/resources/calendar.ics";
    private String userFile = "src/test/resources/users.csv";

    @BeforeEach
    void setUp() throws InvalidPathException {
        calendarRepository = new CalendarRepository(calendarFile, userFile);
        reservationManager = mock(ReservationManager.class);
        reservation = new Reservation("LC3", "AF0001", LocalDate.now(), new Slot(LocalTime.of(10, 0), LocalTime.of(11, 0)), "description", 5, 1);
        date = LocalDate.now();
    }

    @Test
    void should_load_events_for_today() {
        when(reservationManager.loadReservationsForToday(date)).thenReturn(List.of(reservation));
        List<Reservation> events = calendarRepository.loadReservationForToday(date);
        assertNotNull(events);
        assertFalse(events.isEmpty());
        assertEquals("description", events.get(0).description());
    }

    /*@Test
    void should_add_event() {
        doNothing().when(eventManager).addEvent(event);
        calendarRepository.addEvent(event);
        verify(eventManager).addEvent(event);
    }*/

    @Test
    void should_load_room_event_for_a_date() {
        when(reservationManager.loadRoomEventForADate("LC3", date)).thenReturn(List.of(reservation));
        List<Reservation> events = calendarRepository.loadRoomReservationForADate("LC3", date);
        assertNotNull(events);
        assertFalse(events.isEmpty());
        assertEquals("LC3", events.get(0).idRoom());
    }

    @Test
    void should_get_event_for_a_room_for_a_specific_date_and_start_time() {
        when(reservationManager.getReservation(date, "LC3", LocalTime.of(10, 0))).thenReturn(reservation);
        Reservation foundEvent = calendarRepository.getReservation(date, "LC3", LocalTime.of(10, 0));
        assertNotNull(foundEvent);
        assertEquals("LC3", foundEvent.idRoom());
    }

    @Test
    void should_create_calendarRepository_when_path_is_valid() {
        assertNotNull(calendarRepository);
    }

    @Test
    void should_throw_InvalidPathException_when_path_is_null() {
        assertThrows(InvalidPathException.class, () -> new CalendarRepository(null, null));
    }

    @Test
    void should_throw_invalid_path_exception_when_path_is_empty() {
        assertThrows(InvalidPathException.class, () -> new CalendarRepository("", ""));
    }

    @Test
    void should_throw_invalid_path_exception_when_path_is_blank() {
        assertThrows(InvalidPathException.class, () -> new CalendarRepository("   ", " "));
    }
}