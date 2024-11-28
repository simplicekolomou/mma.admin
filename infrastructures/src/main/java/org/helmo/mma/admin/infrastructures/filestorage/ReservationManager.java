package org.helmo.mma.admin.infrastructures.filestorage;

import net.fortuna.ical4j.model.component.VEvent;
import org.helmo.mma.admin.domains.ReservationAndServiceDatas;
import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.domains.entities.User;
import org.helmo.mma.admin.domains.ports.UserAndRoomDao;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * This class is responsible for managing the events.
 */
public class ReservationManager {
    private final CalendarManager calendarManager;
    private final EventConverter eventConverter;

    /**
     * Constructor
     *
     * @param calendarFile   the path to the calendar file
     * @param userAndRoomDao the user and room dao
     * @throws InvalidPathException if the path is invalid
     */
    public ReservationManager(String calendarFile, UserAndRoomDao<User> userAndRoomDao) throws InvalidPathException {
        this.calendarManager = new CalendarManager(calendarFile);
        this.eventConverter = new EventConverter(calendarManager, userAndRoomDao);
    }

    /**
     * Load all the events for a room for a specific date.
     *
     * @param idRoom the room id
     * @param date   the date
     * @return the list of events
     */
    public List<Reservation> loadRoomEventForADate(String idRoom, LocalDate date) {
        List<Reservation> roomEventsForToday = new ArrayList<>();
        for (VEvent vEvent : calendarManager.getAllEvents()) {
            Reservation event = eventConverter.vEventToReservation(vEvent);
            if (event.idRoom().equals(idRoom) && event.date().equals(date)) {
                roomEventsForToday.add(event);
            }
        }
        return roomEventsForToday;
    }

    /**
     * Get the reservation and services for a specific date, room and start time.
     *
     * @param date      the date
     * @param idRoom    the room id
     * @param startTime the start time
     * @return the reservation and services
     */
    public ReservationAndServiceDatas getReservation(LocalDate date, String idRoom, LocalTime startTime) {
        List<Reservation> reservations = loadRoomEventForADate(idRoom, date);
        for (Reservation reservation : reservations) {
            if (reservation.slot().start().equals(startTime)) {
                return new ReservationAndServiceDatas(reservation, new ArrayList<>());
            }
        }
        return null;
    }

    /**
     * Load all the reservations for today.
     *
     * @param today the date
     * @return the list of reservations
     */
    public List<Reservation> loadReservationsForToday(LocalDate today) {
        List<Reservation> todayReservations = new ArrayList<>();
        for (VEvent vEvent : calendarManager.getAllEvents()) {
            LocalDate eventDate = calendarManager.dateFormatter(vEvent.getProperty("DTSTART").get().getValue());
            if (eventDate.equals(today)) {
                Reservation event = eventConverter.vEventToReservation(vEvent);
                todayReservations.add(event);
            }
        }
        return todayReservations;
    }

    /**
     * Add a reservation to the calendar.
     * @param reservation the reservation to be add
     */
    public void addReservation(Reservation reservation) {
        if (reservation != null) {
            calendarManager.loadCalendar();
            calendarManager.getCalendar().add(eventConverter.reservationToVEvent(reservation));
            calendarManager.saveCalendar();
        }
    }

    /**
     * This method is responsible for adding services to a reservation.
     * @param reservation the reservation
     * @param selectedServices the selected services
     */
    public void addServices(Reservation reservation, Set<Integer> selectedServices) {
        // TODO
    }
}
