package org.helmo.mma.admin.infrastructures.filestorage;

import org.helmo.mma.admin.domains.ReservationAndServiceDatas;
import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.domains.entities.User;
import org.helmo.mma.admin.domains.ports.ICalendarRepository;
import org.helmo.mma.admin.domains.ports.UserAndRoomDao;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

/**
 * This class is responsible for managing the calendar repository.
 */
public class CalendarRepository implements ICalendarRepository {
    private final ReservationManager reservationManager;

    /**
     * Constructor of the class CalendarRepository.
     * @param calendarFile the path of the file.
     * @throws InvalidPathException if the path is invalid.
     */
    public CalendarRepository(String calendarFile, UserAndRoomDao<User> userAndRoomDao) throws InvalidPathException {
        this.reservationManager = new ReservationManager(calendarFile, userAndRoomDao);
    }
    @Override
    public List<Reservation> loadReservationForToday(LocalDate date) {
        return reservationManager.loadReservationsForToday(date);
    }
    @Override
    public void addReservationAndServices(Reservation reservation, Set<Integer> selectedServices) {
        reservationManager.addReservation(reservation);
        reservationManager.addServices(reservation, selectedServices);
    }

    @Override
    public List<Reservation> loadRoomReservationForADate(String idRoom, LocalDate date) {
        return reservationManager.loadRoomEventForADate(idRoom, date);
    }
    @Override
    public ReservationAndServiceDatas getReservationAndServices(LocalDate date, String idRoom, LocalTime startTime) {
        return reservationManager.getReservation(date, idRoom, startTime);
    }
}
