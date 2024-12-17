package org.helmo.mma.admin.domains.services;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.ReservationAndServiceDatas;
import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.domains.exceptions.NoConnexionException;
import org.helmo.mma.admin.domains.exceptions.ResourceNotAvailableException;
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
    private ISQLStorage storage;

    /**
     * Constructor
     * @param factory the factory that will create the storage
     */
    public ReservationService(IStorageFactory factory) {
        try{
            this.storage = factory.createSQLStorage();
        }catch (NoConnexionException e){
            LOGGER.error("Erreur lors de la création du service de réservation: " + e.getMessage());
        }
    }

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
    @Override
    public List<Reservation> loadReservationForToday(LocalDate date) {
        try {
            return storage.getReservationDao().loadReservationForToday(date);
        } catch (ResourceNotAvailableException | SQLException e) {
            LOGGER.error("Erreur lors du chargement des réservations d'aujourd'hui: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    @Override
    public List<Reservation> loadRoomReservationForADate(String idRoom, LocalDate date) {
        try {
            return storage.getReservationDao().loadRoomReservationForADate(idRoom, date);
        } catch (ResourceNotAvailableException | SQLException e) {
            LOGGER.error("Erreur lors du chargement des réservations de la salle pour cette date donnée: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    @Override
    public ReservationAndServiceDatas getReservationAndServices(LocalDate date, String idRoom, LocalTime startTime) {
        try{
            return storage.getReservationDao().getReservationAndServices(date, idRoom, startTime);
        }catch (SQLException | ResourceNotAvailableException e) {
            LOGGER.error("Erreur lors de la récupération de la réservation et des services: " + e.getMessage());
        }
        return null;
    }
}
