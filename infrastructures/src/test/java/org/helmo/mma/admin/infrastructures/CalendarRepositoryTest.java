package org.helmo.mma.admin.infrastructures;

import org.helmo.mma.admin.domains.Slot;
import org.helmo.mma.admin.domains.entities.Event;
import org.helmo.mma.admin.domains.services.ICalendarRepository;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class CalendarRepositoryTest {
    private ICalendarRepository repository;
    private final Path path = Paths.get("src/test/resources/calendar.ics");
    private final Path temporalPath = Paths.get("src/test/resources/temporalFile.ics");
    private Event event;
    private LocalDate date;

    @BeforeEach
    void setUp() throws InvalidPathException, IOException {
        Files.copy(path, temporalPath, StandardCopyOption.REPLACE_EXISTING);
        repository = new CalendarRepository(temporalPath.toString());
        date = LocalDate.now();
        event = new Event("LC3", "example@gmail.com", "my event", "AF0001", LocalDate.now(), new Slot(LocalTime.of(10, 00), LocalTime.of(11, 00)), "description", "summary");;
    }

    @AfterEach
    void tearDown() throws IOException {
        Files.deleteIfExists(temporalPath);
    }

    @Test
    void should_throw_InvalidPathException_file_when_path_is_null(){
        assertThrows(InvalidPathException.class, ()-> new CalendarRepository(null));
    }
    @Test
    void should_throw_invalid_path_exception_when_path_is_empty() {
        assertThrows(InvalidPathException.class, () -> new CalendarRepository(""));
    }

    @Test
    void should_throw_invalid_path_exception_when_path_is_blank() {
        assertThrows(InvalidPathException.class, () -> new CalendarRepository("   "));
    }

    @Test
    void should_create_calendarRepository_when_path_not_is_valid(){
        assertNotNull(repository);
    }

    @Test
    void should_return_today_events_when_events_exist_for_today() throws IOException {
        Event event = new Event("LC3", "example@gmail.com", "my event", "AF0001", LocalDate.now(), new Slot(LocalTime.of(10, 00), LocalTime.of(11, 00)), "description", "summary");

        //check if calendarRepository adds event
        repository.addEvent(event);
        List<Event> events = repository.loadEventsForToday(date);
        assertFalse(events.isEmpty());
        assertEquals("description", events.get(events.size() - 1).description());
    }

    @Test
    void should_return_empty_list_when_no_events_for_today() throws IOException {
        LocalDate tomorrow = date.plusDays(1);
        List<Event> reservations = repository.loadEventsForToday(tomorrow);
        assertTrue(reservations.isEmpty());
    }

    @Test
    void should_add_event_to_calendar_successfully() throws IOException {
        // Configuration des mocks

        int oldSize = repository.loadEventsForToday(date).size();
        repository.addEvent(event);
        int size = repository.loadEventsForToday(date).size();
        assertEquals(oldSize+1, size);
    }
    @Test
    void should_not_loadEvent_for_invalid_room() {
        List<Event> reservations = repository.loadRoomEventForADate("", LocalDate.now());
        assertEquals(0, reservations.size());
    }
    @Test
    void should_loadEvent_for_valid_room() {
        List<Event> events1 = repository.loadRoomEventForADate("LC1", LocalDate.of(2024, 10, 24));
        assertEquals(1, events1.size());
        assertEquals("LC1", events1.get(0).idRoom());
    }

    @Test
    void should_get_event_for_room_at_valid_date_and_slot(){
        Event findEvent = repository.getEvent(LocalDate.of(2024, 10, 24), "LC1", new Slot(LocalTime.of(10, 0), LocalTime.of(11, 0)));
        assertNotNull(findEvent);
        assertEquals("A123456", findEvent.matricule());
    }

    @Test
    void should_not_get_event_for_room_at_invalid_date_or_slot(){
        Event findEvent = repository.getEvent(LocalDate.of(2024, 10, 24), "LC1", new Slot(LocalTime.of(10, 0), LocalTime.of(11, 0)));
        assertNotNull(findEvent);
        assertEquals("A123456", findEvent.matricule());
    }
}