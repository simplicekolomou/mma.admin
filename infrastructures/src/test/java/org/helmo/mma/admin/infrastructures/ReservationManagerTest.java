package org.helmo.mma.admin.infrastructures;

import net.fortuna.ical4j.model.component.VEvent;
import net.fortuna.ical4j.model.property.*;
import org.helmo.mma.admin.domains.Slot;
import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;
import org.helmo.mma.admin.infrastructures.filestorage.CalendarManager;
import org.helmo.mma.admin.infrastructures.filestorage.ReservationManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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
    private ReservationManager eventManager;
    private final Path path = Paths.get("src/test/resources/calendar.ics");
    private final Path userFile = Paths.get("src/test/resources/users.csv");
    private final Path temporalPath = Paths.get("src/test/resources/temporalFile.ics");
    @Mock
    private VEvent vEvent;
    private LocalDate date;
    private Reservation reservation;

    @BeforeEach
    void setUp() throws InvalidPathException, IOException {
        Files.copy(path, temporalPath, StandardCopyOption.REPLACE_EXISTING);
        eventManager = new ReservationManager(temporalPath.toString(), userFile.toString());
        calendarManager = mock(CalendarManager.class);
        date = LocalDate.now();
        vEvent = mock(VEvent.class);
        reservation = new Reservation("LC3", "AF0001", date, new Slot(LocalTime.of(10, 0), LocalTime.of(11, 0)),"description", 6, 1);
    }

    @AfterEach
    void tearDown() throws IOException {
        Files.deleteIfExists(temporalPath);
    }

    @Test
    void should_load_room_event_for_a_date() {
        when(calendarManager.getAllEvents()).thenReturn(List.of(vEvent));
        when(vEvent.getProperty("location")).thenReturn(Optional.of(new Location("LC3")));
        when(vEvent.getProperty("DTSTART")).thenReturn(Optional.of(new DtStart<>("20231010T100000")));
        when(vEvent.getProperty("description")).thenReturn(Optional.of(new Description("description")));
        when(vEvent.getProperty("organizer")).thenReturn(Optional.of(new Organizer("MAILTO:example@gmail.com")));
        when(vEvent.getProperty("uid")).thenReturn(Optional.of(new Uid("default_dtstamp-AF0001")));

        eventManager.addEvent(reservation);
        List<Reservation> events = eventManager.loadRoomEventForADate("LC3", date);
        assertNotNull(events);
        assertFalse(events.isEmpty());
        assertEquals("LC3", events.get(0).idRoom());
    }

    @Test
    void should_get_event_for_room_at_valid_date_and_slot() {
        when(calendarManager.getAllEvents()).thenReturn(List.of(vEvent));
        when(vEvent.getProperty("location")).thenReturn(Optional.of(new Location("LC3")));
        when(vEvent.getProperty("DTSTART")).thenReturn(Optional.of(new DtStart<>("20231010T100000")));
        when(vEvent.getProperty("DTEND")).thenReturn(Optional.of(new DtEnd<>("20231010T110000")));
        when(vEvent.getProperty("description")).thenReturn(Optional.of(new Description("description")));
        when(vEvent.getProperty("organizer")).thenReturn(Optional.of(new Organizer("MAILTO:example@gmail.com")));
        when(vEvent.getProperty("uid")).thenReturn(Optional.of(new Uid("default_dtstamp-AF0001")));

        eventManager.addEvent(reservation);
        Reservation foundEvent = eventManager.getReservation(date, "LC3", LocalTime.of(10, 0));
        assertNotNull(foundEvent);
        assertEquals("LC3", foundEvent.idRoom());
    }

    @Test
    void should_load_events_for_today() {
        when(calendarManager.getAllEvents()).thenReturn(List.of(vEvent));
        when(vEvent.getProperty("DTSTART")).thenReturn(Optional.of(new DtStart<>("20231010T100000")));
        when(vEvent.getProperty("description")).thenReturn(Optional.of(new Description("description")));
        when(vEvent.getProperty("organizer")).thenReturn(Optional.of(new Organizer("MAILTO:example@gmail.com")));
        when(vEvent.getProperty("uid")).thenReturn(Optional.of(new Uid("default_dtstamp-AF0001")));

        eventManager.addEvent(reservation);
        List<Reservation> events = eventManager.loadReservationsForToday(date);
        assertNotNull(events);
        assertFalse(events.isEmpty());
    }

    /*@Test
    void should_add_event() {
        eventManager.addEvent(myEvent);
        verify(calendarManager).loadCalendar();
        verify(calendarManager).saveCalendar();
    }*/
}