package org.helmo.mma.admin.infrastructures.filestorage;

import net.fortuna.ical4j.model.Property;
import net.fortuna.ical4j.model.component.VEvent;
import net.fortuna.ical4j.model.property.*;
import org.helmo.mma.admin.domains.ReservationAndServiceDatas;
import org.helmo.mma.admin.domains.Slot;
import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.domains.entities.User;
import org.helmo.mma.admin.domains.ports.UserAndRoomDao;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReservationManagerTest {
    @Mock
    private CalendarManager calendarManager;
    private ReservationManager reservationManager;
    @Mock
    private UserAndRoomDao<User> userAndRoomDao;
    private final Path path = Paths.get("src/test/resources/calendar.ics");
    private final Path temporalPath = Paths.get("src/test/resources/temporalFile.ics");
    @Mock
    private VEvent vEvent;
    private LocalDate date;
    private Reservation reservation;
    private User user;

    @BeforeEach
    void setUp() throws InvalidPathException, IOException {
        Files.copy(path, temporalPath, StandardCopyOption.REPLACE_EXISTING);
        userAndRoomDao = mock(UserAndRoomDao.class);
        reservationManager = new ReservationManager(temporalPath.toString(), userAndRoomDao);
        calendarManager = mock(CalendarManager.class);
        date = LocalDate.now();
        vEvent = mock(VEvent.class);
        user = new User("Joh Doe", "AF0001", "email@gmail.com");
        reservation = new Reservation("LC3", "AF0001", date, new Slot(LocalTime.of(10, 0), LocalTime.of(11, 0)),"description", 6);
    }

    @AfterEach
    void tearDown() throws IOException {
        try {
            Files.deleteIfExists(temporalPath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Test
    void should_add_reservation() {
        when(userAndRoomDao.getById("AF0001")).thenReturn(user);
        reservationManager.addReservation(reservation);
        List<Reservation> reservations = reservationManager.loadRoomEventForADate("LC3", date);
        assertNotNull(reservations);
        assertFalse(reservations.isEmpty());
        assertEquals("LC3", reservations.get(0).idRoom());
    }

    @Test
    void should_not_add_reservation_when_it_is_null() {
        reservationManager.addReservation(null);
        List<Reservation> reservations = reservationManager.loadRoomEventForADate("R03", date);
        assertNotNull(reservations);
        assertTrue(reservations.isEmpty());
    }

    @Test
    void should_load_room_event_for_a_date1() {
        when(userAndRoomDao.getById("AF0001")).thenReturn(user);
        when(calendarManager.getAllEvents()).thenReturn(List.of(vEvent));
        when(vEvent.getProperty("location")).thenReturn(Optional.of(new Location("LC3")));
        when(vEvent.getProperty("DTSTART")).thenReturn(Optional.of(new DtStart<>("20231010T100000")));
        when(vEvent.getProperty("description")).thenReturn(Optional.of(new Description("description")));
        when(vEvent.getProperty("organizer")).thenReturn(Optional.of(new Organizer("MAILTO:example@gmail.com")));
        when(vEvent.getProperty("uid")).thenReturn(Optional.of(new Uid("default_dtstamp-AF0001")));

        reservationManager.addReservation(reservation);
        List<Reservation> events = reservationManager.loadRoomEventForADate("LC3", date);
        assertNotNull(events);
        assertFalse(events.isEmpty());
        assertEquals("LC3", events.get(0).idRoom());
    }

    @Test
    void should_load_room_event_for_a_date() {
        when(userAndRoomDao.getById("AF0001")).thenReturn(user);
        when(calendarManager.getAllEvents()).thenReturn(List.of(vEvent));
        when(vEvent.getProperty("location")).thenReturn(Optional.of(new Location("LC3")));
        when(vEvent.getProperty("DTSTART")).thenReturn(Optional.of(new DtStart<>("20231010T100000")));
        when(vEvent.getProperty("description")).thenReturn(Optional.of(new Description("description")));
        when(vEvent.getProperty("organizer")).thenReturn(Optional.of(new Organizer("MAILTO:example@gmail.com")));
        when(vEvent.getProperty("uid")).thenReturn(Optional.of(new Uid("default_dtstamp-AF0001")));

        reservationManager.addReservation(reservation);
        List<Reservation> events = reservationManager.loadRoomEventForADate("LC3", date);
        assertNotNull(events);
        assertFalse(events.isEmpty());
        assertEquals("LC3", events.get(0).idRoom());
    }

    @Test
    void should_get_event_for_room_at_valid_date_and_slot() {
        when(userAndRoomDao.getById("AF0001")).thenReturn(user);
        when(calendarManager.getAllEvents()).thenReturn(List.of(vEvent));
        when(vEvent.getProperty("location")).thenReturn(Optional.of(new Location("LC3")));
        when(vEvent.getProperty("DTSTART")).thenReturn(Optional.of(new DtStart<>("20231010T100000")));
        when(vEvent.getProperty("DTEND")).thenReturn(Optional.of(new DtEnd<>("20231010T110000")));
        when(vEvent.getProperty("description")).thenReturn(Optional.of(new Description("description")));
        when(vEvent.getProperty("organizer")).thenReturn(Optional.of(new Organizer("MAILTO:example@gmail.com")));
        when(vEvent.getProperty("uid")).thenReturn(Optional.of(new Uid("default_dtstamp-AF0001")));

        reservationManager.addReservation(reservation);
        Reservation foundEvent = reservationManager.getReservation(date, "LC3", LocalTime.of(10, 0)).reservation();
        assertNotNull(foundEvent);
        assertEquals("LC3", foundEvent.idRoom());
    }

    @Test
    void should_return_null_when_no_event_for_today() {
        when(userAndRoomDao.getById("AF0001")).thenReturn(user);
        when(calendarManager.getAllEvents()).thenReturn(List.of());
        ReservationAndServiceDatas foundEvent = reservationManager.getReservation(date, "R03", LocalTime.of(15, 0));
        assertNull(foundEvent);
    }

    @Test
    void should_load_events_for_today() {
        when(userAndRoomDao.getById("AF0001")).thenReturn(user);
        when(calendarManager.getAllEvents()).thenReturn(List.of(vEvent));
        when(vEvent.getProperty("DTSTART")).thenReturn(Optional.of(new DtStart<>("20231010T100000")));
        when(vEvent.getProperty("description")).thenReturn(Optional.of(new Description("description")));
        when(vEvent.getProperty("organizer")).thenReturn(Optional.of(new Organizer("MAILTO:example@gmail.com")));
        when(vEvent.getProperty("uid")).thenReturn(Optional.of(new Uid("default_dtstamp-AF0001")));

        reservationManager.addReservation(reservation);
        List<Reservation> events = reservationManager.loadReservationsForToday(date);
        assertNotNull(events);
        assertFalse(events.isEmpty());
    }
}