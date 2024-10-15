package org.helmo.mma.admin.infrastructures;

import org.helmo.mma.admin.domains.Event;
import org.helmo.mma.admin.domains.services.ICalendarRepository;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CalendarRepositoryTest {
    private ICalendarRepository repository;
    private String path = "src/test/resources/calendar.ics";
    @Mock
    private Event eventMock;
    private LocalDate date;
    private List<Event> events;

    @BeforeEach
    void setUp() throws InvalidPathException {
        repository = new CalendarRepository(path);
        date = LocalDate.of(2024, 10, 15);
        events = new ArrayList<>();
        eventMock = mock(Event.class);
    }

    @Test
    void should_throw_InvalidPathException_file_when_path_is_null(){
        assertThrows(InvalidPathException.class, ()->{
            new CalendarRepository(null);
        });
    }
    @Test
    void should_throw_invalid_path_exception_when_path_is_empty() {
        assertThrows(InvalidPathException.class, () -> {
            new CalendarRepository("");
        });
    }

    @Test
    void should_throw_invalid_path_exception_when_path_is_blank() {
        assertThrows(InvalidPathException.class, () -> {
            new CalendarRepository("   ");
        });
    }

    @Test
    void should_create_calendarRepository_when_path_not_null(){
        assertNotNull(repository);
    }

    @Test
    void should_return_today_events_when_events_exist_for_today() throws IOException {
        when(eventMock.beginDate()).thenReturn(date);
        when(eventMock.endDate()).thenReturn(date);
        when(eventMock.summary()).thenReturn("Test Event");

        //check if calendarRepository is initilize
        repository.getTodayEvents().add(eventMock);

        List<Event> events = repository.loadEventsForToday(date);
        assertFalse(events.isEmpty());
        assertEquals("Test Event", events.get(0).summary());
    }

    @Test
    void should_return_empty_list_when_no_events_for_today() throws IOException {
        LocalDate tomorrow = date.plusDays(1);
        List<Event> events = repository.loadEventsForToday(tomorrow);
        assertTrue(events.isEmpty());
    }

    @Test
    void should_add_event_to_calendar_successfully() throws IOException {
        // Configuration des mocks
        when(eventMock.summary()).thenReturn("Mock Event");
        when(eventMock.idRoom()).thenReturn("LC2");
        when(eventMock.matricule()).thenReturn("P070039");
        when(eventMock.email()).thenReturn("organizer@example.com");
        when(eventMock.beginDate()).thenReturn(date);
        when(eventMock.endDate()).thenReturn(date);
        when(eventMock.beginTime()).thenReturn(LocalTime.of(10, 0));
        when(eventMock.endTime()).thenReturn(LocalTime.of(11, 0));
        when(eventMock.description()).thenReturn("This is a test event.");

        int oldSize = repository.loadEventsForToday(date).size();
        repository.addEvent(eventMock);
        assertEquals(oldSize +1, repository.loadEventsForToday(date).size());
    }

    /*@Test
    void shoul_addEvent_to_calendar() throws IOException {
        Event event = new Event(
            "LC3", "A220004", "exemple@helmo.be", date, date, LocalTime.now(), LocalTime.now().plusMinutes(30), "reunion des etudiants", "election des chefs de classes"
        );
        repository.addEvent(event);
        repository.loadEventsForToday(date);
        List<Event> events = repository.getTodayEvents();
        System.out.println("La taille : "+events.size());
        assertTrue(events.contains(event));
    }*/

    @Test
    void loadEventForRoomDate() {
        repository.loadEventForRoomDate("", LocalDate.now());
    }
}