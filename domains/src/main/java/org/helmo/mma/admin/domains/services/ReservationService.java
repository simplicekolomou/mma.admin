package org.helmo.mma.admin.domains.services;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.ReservationAndServiceDatas;
import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.domains.ports.ICalendarRepository;
import org.helmo.mma.admin.domains.ports.ISQLStorage;
import org.helmo.mma.admin.domains.ports.IStorageFactory;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

/**
 * This class is a service that allows to manage the reservations
 */
public class ReservationService implements ICalendarRepository {
    private static final Logger LOGGER = LogManager.getLogger();
    private final ISQLStorage storage;

    /**
     * Constructor
     * @param factory the factory that will create the storage
     */
    public ReservationService(IStorageFactory factory) {
        this.storage = factory.createSQLStorage();
    }

    /**
     * This method allows to add a reservation and the services selected by the user
     * @param reservation the reservation to add
     * @param selectedServices the services selected by the user
     */
    @Override
    public void addReservationAndServices(Reservation reservation, Set<Integer> selectedServices) {
        try{
            storage.beginTransaction();
            storage.getReservationDao().addReservation(reservation);
            int idReservation = storage.getReservationDao().getLastReservationId();
            Map<Integer, List<Integer>> services = loadSelectedServices(selectedServices, idReservation);
            storage.getReservationServicesDao().createReservationService(services);
            storage.commitTransaction();
        }catch (Exception e) {
            storage.rollbackTransaction();
            LOGGER.error("Erreur lors de l'ajout de la réservation et des services: " + e.getMessage());
        }
    }

    private Map<Integer, List<Integer>> loadSelectedServices(Set<Integer> selectedServices, int idReservation) {
        Map<Integer, List<Integer>> services = new HashMap<>();
        services.put(idReservation, new ArrayList<>(selectedServices));
        return services;
    }

    /**
     * This method allows to load the reservations for today
     * @param date the date of today
     * @return the list of reservations for today
     */
    @Override
    public List<Reservation> loadReservationForToday(LocalDate date) {
        try {
            return storage.getReservationDao().loadReservationForToday(date);
        } catch (SQLException e) {
            LOGGER.error("Erreur lors du chargement des réservations d'aujourd'hui: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    /**
     * This method allows to load the reservations for a specific date
     * @param date the date of the reservations
     * @return the list of reservations for the date
     */
    @Override
    public List<Reservation> loadRoomReservationForADate(String idRoom, LocalDate date) {
        try {
            return storage.getReservationDao().loadRoomReservationForADate(idRoom, date);
        } catch (SQLException e) {
            LOGGER.error("Erreur lors du chargement des réservations de la salle pour cette date donnée: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    /**
     * This method allows to get the reservation and the services for
     * @param date the date of the reservation
     * @param idRoom the id of the room
     * @param startTime the start time of the reservation
     * @return the reservation and the services if they exist, null otherwise
     */
    @Override
    public ReservationAndServiceDatas getReservationAndServices(LocalDate date, String idRoom, LocalTime startTime) {
        try{
            return storage.getReservationDao().getReservationAndServices(date, idRoom, startTime);
        }catch (SQLException e) {
            LOGGER.error("Erreur lors de la récupération de la réservation et des services: " + e.getMessage());
        }
        return null;
    }
}
