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
    private final UserAndRoomDao<User> userAndRoomDao;

    /**
     * Constructor of the class CalendarRepository.
     * @param calendarFile the path of the file.
     * @throws InvalidPathException if the path is invalid.
     */
    public CalendarRepository(String calendarFile, UserAndRoomDao<User> userAndRoomDao) throws InvalidPathException {
        this.userAndRoomDao = userAndRoomDao;
        this.reservationManager = new ReservationManager(calendarFile, userAndRoomDao);
    }

    /**
     * This methode is used to load all the events for today.
     * @param date the date.
     * @return a list of events.
     */
    @Override
    public List<Reservation> loadReservationForToday(LocalDate date) {
        return reservationManager.loadReservationsForToday(date);
    }

    /**
     * This methode is used to add an event.
     * @param reservation the event to be added.
     */
    @Override
    public void addReservationAndServices(Reservation reservation, Set<Integer> selectedServices) {
        reservationManager.addReservation(reservation);
        reservationManager.addServices(reservation, selectedServices);
    }

    /**
     * This method is used to load all the events for a room for a specific date.
     * @param idRoom : the id of the room.
     * @param date : the date.
     * @return : a list of today's events.
     */
    @Override
    public List<Reservation> loadRoomReservationForADate(String idRoom, LocalDate date) {
        return reservationManager.loadRoomEventForADate(idRoom, date);
    }

    /**
     * This method is used to get an event for a room for a specific date and start time.
     * @param date : the date.
     * @param idRoom : the id of the room.
     * @param startTime : the start time.
     * @return : an event if it exists, otherwise null.
     */
    @Override
    public ReservationAndServiceDatas getReservationAndServices(LocalDate date, String idRoom, LocalTime startTime) {
        return reservationManager.getReservation(date, idRoom, startTime);
    }
}
