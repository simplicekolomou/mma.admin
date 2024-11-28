package org.helmo.mma.admin.domains.ports;
import org.helmo.mma.admin.domains.ReservationAndServiceDatas;
import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.domains.exceptions.OccupiedException;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

/**
 * This interface is used to manage the calendar repository.
 */
public interface ICalendarRepository {
    /**
     * This methode is used to load all the events for today.
     * @param date the date.
     * @return a list of events.
     */
    List<Reservation> loadReservationForToday(LocalDate date) throws IOException;

    /**
     * This method allows to add a reservation and the services selected by the user
     * @param reservation the reservation to add
     * @param selectedServices the services selected by the user
     */
    void addReservationAndServices(Reservation reservation, Set<Integer> selectedServices) throws OccupiedException;

    /**
     * This method allows to load the reservations for a specific date
     * @param date the date of the reservations
     * @return the list of reservations for the date
     */
    List<Reservation> loadRoomReservationForADate(String idRoom, LocalDate date);

    /**
     * This method allows to get the reservation and the services for
     * @param date the date of the reservation
     * @param idRoom the id of the room
     * @param startTime the start time of the reservation
     * @return the reservation and the services if they exist, null otherwise
     */
    ReservationAndServiceDatas getReservationAndServices(LocalDate date, String idRoom, LocalTime startTime);
}
