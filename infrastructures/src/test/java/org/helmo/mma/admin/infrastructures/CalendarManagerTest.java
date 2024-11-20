package org.helmo.mma.admin.infrastructures;

import net.fortuna.ical4j.model.Calendar;
import net.fortuna.ical4j.model.component.VEvent;
import org.helmo.mma.admin.domains.Slot;
import org.helmo.mma.admin.domains.entities.Event;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CalendarManagerTest {
    private CalendarManager calendarManager;
    private final Path path = Paths.get("src/test/resources/calendar.ics");
    private final Path temporalPath = Paths.get("src/test/resources/temporalFile.ics");

    @BeforeEach
    void setUp() throws InvalidPathException, IOException {
        Files.copy(path, temporalPath, StandardCopyOption.REPLACE_EXISTING);
        calendarManager = new CalendarManager(path.toString());
    }
    @AfterEach
    void tearDown() throws IOException {
        Files.deleteIfExists(temporalPath);
    }

    @Test
    void should_throw_InvalidPathException_file_when_path_is_null(){
        assertThrows(InvalidPathException.class, ()-> new CalendarManager(null));
    }

    @Test
    void should_throw_invalid_path_exception_when_path_is_empty() {
        assertThrows(InvalidPathException.class, () -> new CalendarManager(""));
    }

    @Test
    void should_throw_invalid_path_exception_when_path_is_blank() {
        assertThrows(InvalidPathException.class, () -> new CalendarManager("   "));
    }

    @Test
    void should_create_calendarRepository_when_path_is_valid(){
        assertNotNull(calendarManager);
    }

    @Test
    void should_return_a_list_of_events() {
        List<VEvent> events = calendarManager.getAllEvents();
        assertNotNull(events);
        assertFalse(events.isEmpty());
    }

    @Test
    void should_load_calendar() {
        calendarManager.loadCalendar();
        Calendar calendar = calendarManager.getCalendar();
        assertNotNull(calendar);
    }
    @Test
    void should_save_calendar() throws IOException {
        calendarManager.loadCalendar();
        calendarManager.saveCalendar();
        assertTrue(Files.exists(temporalPath));
    }

    @Test
    void should_format_date_correctly() {
        String dateTime = "20231010T123000";
        LocalDate date = calendarManager.dateFormatter(dateTime);
        assertEquals(LocalDate.of(2023, 10, 10), date);
    }

    @Test
    void should_throw_exception_for_invalid_date_format() {
        String invalidDateTime = "invalid_date";
        assertThrows(IllegalArgumentException.class, () -> calendarManager.dateFormatter(invalidDateTime));
    }
}