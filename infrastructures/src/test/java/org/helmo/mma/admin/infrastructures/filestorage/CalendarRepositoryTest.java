package org.helmo.mma.admin.infrastructures.filestorage;

import org.helmo.mma.admin.domains.ReservationAndServiceDatas;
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
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.when;

class CalendarRepositoryTest {
    @Mock
    private ReservationManager reservationManager;
    private CalendarRepository calendarRepository;
    private Reservation reservation;
    @Mock
    private ReservationAndServiceDatas reservationServicesDatas;
    @Mock
    private UserAndRoomDao<User> userAndRoomDao;
    private User user;
    private LocalDate date;
    private final String path = "src/test/resources/calendar.ics";
    private final String tempPath = "src/test/resources/temp.ics";
    private final String userFile = "src/test/resources/users.csv";

    @BeforeEach
    void setUp() throws InvalidPathException, IOException {
        Files.copy(Path.of(path), Path.of(tempPath), StandardCopyOption.REPLACE_EXISTING);
        userAndRoomDao = mock(UserAndRoomDao.class);
        user = new User("Joh Doe", "AF0001", "example@gmail.com");
        reservationManager = mock(ReservationManager.class);
        calendarRepository = new CalendarRepository(path, userAndRoomDao);
        reservationServicesDatas = mock(ReservationAndServiceDatas.class);
        reservation = new Reservation("LC3", "AF0001", LocalDate.now(), new Slot(LocalTime.of(10, 0), LocalTime.of(11, 0)), "description", 5);
        date = LocalDate.now();
    }

    @AfterEach
    void tearDown() throws Exception {
        Files.deleteIfExists(Path.of(tempPath));
    }

    @Test
    void should_initialize_calendarRepository() {
        assertNotNull(calendarRepository);
    }

    @Test
    void should_load_reservations_for_today() {
        when(userAndRoomDao.getById("AF0001")).thenReturn(user);
        calendarRepository.addReservationAndServices(reservation, null);
        doReturn(List.of(reservation)).when(reservationManager).loadReservationsForToday(date);
        List<Reservation> reservations = calendarRepository.loadReservationForToday(date);
        assertFalse(reservations.isEmpty());
        assertEquals("description", reservations.get(0).description());
    }

    @Test
    void should_load_room_event_for_a_date() {
        doReturn(List.of(reservation)).when(reservationManager).loadReservationsForToday(date);
        List<Reservation> reservations = calendarRepository.loadRoomReservationForADate("LC3", date);
        assertNotNull(reservations);
        assertFalse(reservations.isEmpty());
        assertEquals("LC3", reservations.get(0).idRoom());
    }

    @Test
    void should_get_reservation_for_a_room_for_a_specific_date_and_start_time() {
        doReturn(reservationManager.loadRoomEventForADate("LC3", date)).when(reservationManager).loadRoomEventForADate("LC3", date);
        //when(reservationManager.getReservation(date, "LC3", LocalTime.of(10, 0))).thenReturn(reservationServicesDatas);
        ReservationAndServiceDatas foundReservation = calendarRepository.getReservationAndServices(date, "LC3", LocalTime.of(10, 0));
        assertNotNull(foundReservation);
        assertEquals("LC3", foundReservation.reservation().idRoom());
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
        assertThrows(InvalidPathException.class, () -> new CalendarRepository("", null));
    }

    @Test
    void should_throw_invalid_path_exception_when_path_is_blank() {
        assertThrows(InvalidPathException.class, () -> new CalendarRepository("   ", null));
    }
}