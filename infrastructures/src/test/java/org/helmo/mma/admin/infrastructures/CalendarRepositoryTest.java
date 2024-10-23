package org.helmo.mma.admin.infrastructures;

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
import static org.mockito.Mockito.when;

class CalendarRepositoryTest {
    private ICalendarRepository repository;
    private final Path path = Paths.get("src/test/resources/calendar.ics");
    private final Path temporalPath = Paths.get("src/test/resources/temporalFile.ics");
    @Mock
    private Event resevationMock;
    private LocalDate date;

    @BeforeEach
    void setUp() throws InvalidPathException, IOException {
        Files.copy(path, temporalPath, StandardCopyOption.REPLACE_EXISTING);
        repository = new CalendarRepository(path.toString());
        date = LocalDate.of(2024, 10, 15);
        resevationMock = mock(Event.class);
    }

    @AfterEach
    void tearDown() throws IOException {
        Files.deleteIfExists(temporalPath);
    }

    /*@Test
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
    void should_create_calendarRepository_when_path_not_null(){
        assertNotNull(repository);
    }

    @Test
    void should_return_today_events_when_events_exist_for_today() throws IOException {
        when(resevationMock.date()).thenReturn(date);
        when(resevationMock.date()).thenReturn(date);
        when(resevationMock.description()).thenReturn("Test Event");

        //check if calendarRepository is initilize
        List<Event> reservations = repository.loadEventsForToday(date);
        reservations.add(resevationMock);
        assertFalse(reservations.isEmpty());
        assertEquals("Test Event", reservations.get(reservations.size() - 1).description());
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
        when(resevationMock.description()).thenReturn("Mock Event");
        when(resevationMock.idRoom()).thenReturn("LC2");
        when(resevationMock.matricule()).thenReturn("P070039");
        when(resevationMock.email()).thenReturn("organizer@example.com");
        when(resevationMock.date()).thenReturn(date);
        when(resevationMock.date()).thenReturn(date);
        when(resevationMock.slot().start()).thenReturn(LocalTime.of(10, 0));
        when(resevationMock.slot().end()).thenReturn(LocalTime.of(11, 0));
        when(resevationMock.description()).thenReturn("This is a test event.");

        int oldSize = repository.loadEventsForToday(date).size();
        repository.addReservation(resevationMock);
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
        List<Event> events1 = repository.loadRoomEventForADate("LC1", LocalDate.of(2024, 10, 15));
        assertEquals(1, events1.size());
        assertEquals("LC1", events1.get(0).idRoom());
    }
*/
}