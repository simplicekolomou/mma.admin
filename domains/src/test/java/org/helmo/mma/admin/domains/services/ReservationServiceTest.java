package org.helmo.mma.admin.domains.services;

import org.helmo.mma.admin.domains.Slot;
import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.domains.exceptions.NoConnexionException;
import org.helmo.mma.admin.domains.exceptions.ResourceNotAvailableException;
import org.helmo.mma.admin.domains.ports.ISQLStorage;
import org.helmo.mma.admin.domains.ports.IStorageFactory;
import org.helmo.mma.admin.domains.ports.ReservationDao;
import org.helmo.mma.admin.domains.ports.ReservationServicesDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.mockito.Mockito.*;

class ReservationServiceTest {
    @Mock
    private IStorageFactory mockFactory;
    @Mock
    private ISQLStorage mockStorage;
    private ReservationService reservationService;
    @Mock
    private ReservationDao mockReservationDao;

    @BeforeEach
    void setUp() throws NoConnexionException {
        mockFactory = mock(IStorageFactory.class);
        mockStorage = mock(ISQLStorage.class);
        mockReservationDao = mock(ReservationDao.class);
        when(mockFactory.createSQLStorage()).thenReturn(mockStorage);
        when(mockStorage.getReservationDao()).thenReturn(mockReservationDao);
        when(mockStorage.getReservationServicesDao()).thenReturn(mock(ReservationServicesDao.class));
        reservationService = new ReservationService(mockFactory);
    }

    @Test
    void should_add_reservation_and_services() throws SQLException, ResourceNotAvailableException {
        Reservation reservation = new Reservation("R01", "A123456", LocalDate.of(2024, 11, 3), new Slot(LocalTime.of(10, 0), LocalTime.of(11, 0)), "Meeting", 5);
        Set<Integer> services = new HashSet<>(List.of(1, 2));

        reservationService.addReservationAndServices(reservation, services);

        verify(mockStorage.getReservationDao(), times(1)).addReservation(reservation);
        verify(mockStorage.getReservationDao(), times(1)).getLastReservationId();
        verify(mockStorage.getReservationServicesDao(), times(1)).createReservationService(anyMap());
        verify(mockStorage, times(1)).commitTransaction();
    }

    @Test
    void should_load_reservation_for_today() throws SQLException, ResourceNotAvailableException {
        LocalDate today = LocalDate.now();
        reservationService.loadReservationForToday(today);

        verify(mockStorage.getReservationDao(), times(1)).loadReservationForToday(today);
    }

    @Test
    void should_load_room_reservation_for_a_date() throws SQLException, ResourceNotAvailableException {
        String roomId = "R01";
        LocalDate date = LocalDate.of(2024, 11, 3);
        reservationService.loadRoomReservationForADate(roomId, date);

        verify(mockStorage.getReservationDao(), times(1)).loadRoomReservationForADate(roomId, date);
    }

    @Test
    void should_get_reservation_and_services() throws SQLException, ResourceNotAvailableException {
        LocalDate date = LocalDate.of(2024, 11, 3);
        String roomId = "R01";
        LocalTime startTime = LocalTime.of(10, 0);
        reservationService.getReservationAndServices(date, roomId, startTime);

        verify(mockStorage.getReservationDao(), times(1)).getReservationAndServices(date, roomId, startTime);
    }
}