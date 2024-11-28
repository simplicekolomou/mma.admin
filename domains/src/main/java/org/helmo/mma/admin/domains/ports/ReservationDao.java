package org.helmo.mma.admin.domains.ports;

import org.helmo.mma.admin.domains.ReservationAndServiceDatas;
import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.domains.exceptions.ResourceNotAvailableException;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * This interface is used to define the methods that will be used to interact with the database
 * for the Reservation entity.
 */
public interface ReservationDao {

    /**
     * This method is used to add a reservation
     * @param reservation the reservation to add
     * @throws ResourceNotAvailableException if an error occurs
     */
    void addReservation(Reservation reservation) throws SQLException, ResourceNotAvailableException;

    /**
     * Load all reservations for a specific date
     *
     * @param date the date
     * @return a list of reservations
     * @throws ResourceNotAvailableException if an error occurs
     */
    List<Reservation> loadReservationForToday(LocalDate date) throws SQLException, ResourceNotAvailableException;

    /**
     * Load all reservations for a specific room
     *
     * @param idRoom the room id
     * @return a list of reservations
     * @throws ResourceNotAvailableException if an error occurs
     */
    List<Reservation> loadRoomReservationForADate(String idRoom, LocalDate date) throws SQLException, ResourceNotAvailableException;

    /**
     * This method is used to add a service to a reservation and load it
     * @param date the date of the reservation
     * @param idRoom the room id
     * @param startTime the start time of the reservation
     * @return the reservation and services
     * @throws ResourceNotAvailableException if an error occurs
     */
    ReservationAndServiceDatas getReservationAndServices(LocalDate date, String idRoom, LocalTime startTime) throws SQLException, ResourceNotAvailableException;

    /**
     * This methode is used to get the last reservation id
     * @return the last reservation id
     * @throws ResourceNotAvailableException if an error occurs
     */
    int getLastReservationId() throws SQLException, ResourceNotAvailableException;
}
