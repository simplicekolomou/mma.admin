package org.helmo.mma.admin.infrastructures.mapper;

import org.helmo.mma.admin.domains.*;
import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.entities.User;
import org.helmo.mma.admin.domains.ports.UserAndRoomDao;
import org.helmo.mma.admin.infrastructures.filestorage.RoomRepository;
import org.helmo.mma.admin.infrastructures.filestorage.UsersRepository;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class ReservationMapperTest {
    private List<User> users;
    private List<Room> rooms;
    private UserAndRoomDao<User> userRepo;
    private UserAndRoomDao<Room> roomRepo;
    private ReservationMapper mapper;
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
        users = userRepo.getAll();
        rooms = roomRepo.getAll();
        mapper = new ReservationMapper(userRepo, roomRepo);
    }

    @AfterEach
    void tearDown() throws IOException {
        Files.deleteIfExists(userTemporal);
        Files.deleteIfExists(roomtemporal);
    }

    @Test
    void should_convert_event_to_reservationDatas() {
        Reservation reservation = new Reservation("LC1", "F678901", LocalDate.now(), new Slot(LocalTime.of(9, 00), LocalTime.of(10, 00)), "test reservation", 12, 1);

        ReservationDatas reservationDatas = mapper.ReservationToReservationDto(reservation);

        assertEquals("Learning Center 1", reservationDatas.room());
        assertEquals(20, reservationDatas.capacity());
        assertEquals(reservation.slot(), reservationDatas.slot());
        assertEquals(reservation.date(), reservationDatas.date());
    }

    /*@Test
    void should_convert_reservation_to_event() {
        Reservation reservation = new Reservation("LC1", "F678901", LocalDate.now(), new Slot(LocalTime.of(8, 00), LocalTime.of(12, 00)), "description", 12, 1);
        Reservation reservation1 = mapper.(reservation);
        assertEquals(reservation1.slot(), reservation.slot());
        assertTrue(reservation1.idRoom().equals(reservation.idRoom()));
    }*/
}