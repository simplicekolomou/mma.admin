package org.helmo.mma.admin.infrastructures.filestorage;

import net.fortuna.ical4j.model.Parameter;
import net.fortuna.ical4j.model.Property;
import net.fortuna.ical4j.model.component.VEvent;
import net.fortuna.ical4j.model.parameter.Cn;
import net.fortuna.ical4j.model.property.*;
import org.helmo.mma.admin.domains.Slot;
import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.domains.entities.User;
import org.helmo.mma.admin.domains.ports.UserAndRoomDao;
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
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class EventConverterTest {
    private CalendarManager calendarManager;
    private EventConverter eventConverter;
    @Mock
    private UserAndRoomDao<User> userAndRoomDao;
    private final Path path = Paths.get("src/test/resources/calendar.ics");
    private final Path temporalPath = Paths.get("src/test/resources/temporalFile.ics");

    @BeforeEach
    void setUp() throws IOException, InvalidPathException {
        Files.copy(path, temporalPath, StandardCopyOption.REPLACE_EXISTING);
        calendarManager = new CalendarManager(temporalPath.toString());
        userAndRoomDao = mock(UserAndRoomDao.class);
        eventConverter = new EventConverter(calendarManager, userAndRoomDao);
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
    void should_convert_reservation_to_vevent() {
        // Arrange
        User user = new User("John Doe", "AF0001", "email@gmail.com");
        when(userAndRoomDao.getById("AF0001")).thenReturn(user);
        Reservation reservation = new Reservation("LC3", "AF0001", LocalDate.now(), new Slot(LocalTime.of(10, 0), LocalTime.of(11, 0)), "description", 6);

        // Act
        VEvent vEvent = eventConverter.reservationToVEvent(reservation);

        // Assert
        assertNotNull(vEvent);
        assertEquals("LC3", vEvent.getProperty(Property.LOCATION).get().getValue());
        assertEquals("description", vEvent.getProperty(Property.DESCRIPTION).get().getValue());
        assertEquals("MAILTO:email@gmail.com", vEvent.getProperty(Property.ORGANIZER).get().getValue());
        assertEquals("John Doe", vEvent.getProperty(Property.ORGANIZER).get().getParameter(Parameter.CN).get().getValue());
    }

    @Test
    void should_convert_vevent_to_reservation() {
        // Arrange
        User user = new User("John Doe", "AF0001", "email@gmail.com");
        when(userAndRoomDao.getById("AF0001")).thenReturn(user);
        LocalDateTime startDateTime = LocalDateTime.of(LocalDate.now(), LocalTime.of(10, 0));
        LocalDateTime endDateTime = LocalDateTime.of(LocalDate.now(), LocalTime.of(11, 0));
        VEvent vEvent = new VEvent();
        vEvent.add(new DtStart<>(startDateTime));
        vEvent.add(new DtEnd<>(endDateTime));
        vEvent.add(new Description("description"));
        vEvent.add(new Location("LC3"));
        vEvent.add(new Uid("default_dtstamp-AF0001"));
        vEvent.add(new Organizer("MAILTO:email@gmail.com"));
        vEvent.getProperty(Property.ORGANIZER).get().add(new Cn("John Doe"));

        // Act
        Reservation reservation = eventConverter.vEventToReservation(vEvent);

        // Assert
        assertNotNull(reservation);
        assertEquals("LC3", reservation.idRoom());
        assertEquals("AF0001", reservation.matricule());
        assertEquals(LocalDate.now(), reservation.date());
        assertEquals(LocalTime.of(10, 0), reservation.slot().start());
        assertEquals(LocalTime.of(11, 0), reservation.slot().end());
        assertEquals("description", reservation.description());
    }
}