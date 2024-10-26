package org.helmo.mma.admin.infrastructures.mapper;

import org.helmo.mma.admin.domains.*;
import org.helmo.mma.admin.domains.entities.Event;
import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.entities.User;
import org.helmo.mma.admin.domains.services.ICSVRepository;
import org.helmo.mma.admin.domains.services.ICalendarRepository;
import org.helmo.mma.admin.infrastructures.CalendarRepository;
import org.helmo.mma.admin.infrastructures.RoomRepository;
import org.helmo.mma.admin.infrastructures.UsersRepository;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import javax.swing.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class EventMapperTest {
    private AllUsers users;
    private AllRooms rooms;
    private ICSVRepository<User> userRepo;
    private ICSVRepository<Room> roomRepo;
    private EventMapper mapper;
    private final Path userfile = Paths.get("src/test/resources/users.csv");
    private final Path userTemporal = Paths.get("src/test/resources/usersTemporalFile.csv");
    private final Path roomFile = Paths.get("src/test/resources/rooms.csv");
    private final Path roomtemporal = Paths.get("src/test/resources/roomsTemporalFile.csv");
    @BeforeEach
    void setUp() throws IOException, InvalidPathException {
        Files.copy(userfile, userTemporal, StandardCopyOption.REPLACE_EXISTING);
        Files.copy(roomFile, roomtemporal, StandardCopyOption.REPLACE_EXISTING);
        userRepo = new UsersRepository(userTemporal.toString());
        roomRepo = new RoomRepository(roomtemporal.toString());
        users = new AllUsers(userRepo);
        rooms = new AllRooms(roomRepo);
        mapper = new EventMapper(users, rooms);
    }

    @AfterEach
    void tearDown() throws IOException {
        Files.deleteIfExists(userTemporal);
        Files.deleteIfExists(roomtemporal);
    }

    @Test
    void should_convert_event_to_reservationDatas() {
        Event event = new Event("LC1", "example@gmail.com", "test event", "F678901", LocalDate.now(), new Slot(LocalTime.of(9, 00), LocalTime.of(10, 00)), "description", "summary");

        ReservationDatas reservationDatas = mapper.eventToEventDTO(event);

        assertEquals("Learning Center 1", reservationDatas.room());
        assertEquals(20, reservationDatas.capacity());
        assertEquals(event.slot(), reservationDatas.slot());
        assertEquals(event.date(), reservationDatas.date());
    }

    @Test
    void should_convert_reservation_to_event() {
        Reservation reservation = new Reservation("LC1", "F678901", LocalDate.now(), new Slot(LocalTime.of(8, 00), LocalTime.of(12, 00)), "description", "summary", 12);
        Event event = mapper.reservationToEvent(reservation);
        assertEquals(event.slot(), reservation.slot());
        assertTrue(event.idRoom().equals(reservation.idRoom()));
    }
}