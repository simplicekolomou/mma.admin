package org.helmo.mma.admin.domains.services;
import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.domains.exceptions.OccupiedException;
import org.helmo.mma.admin.domains.ports.ICalendarRepository;
import org.helmo.mma.admin.domains.ports.ISQLStorage;
import org.helmo.mma.admin.domains.ports.IStorageFactory;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

public class ReservationService implements ICalendarRepository {
    private final IStorageFactory factory;
    private final ISQLStorage storage;

    public ReservationService(IStorageFactory factory) {
        this.factory = factory;
        this.storage = factory.createSQLStorage();
    }

    @Override
    public void addReservation(Reservation reservation, Set<Integer> selectedServices) throws OccupiedException {
        try{
            storage.beginTransaction();
            storage.getReservationDao().addReservation(reservation);
            int idReservation = storage.getReservationDao().getLastReservationId();
            Map<Integer, Integer> services = loadSelectedServices(selectedServices, idReservation);
            storage.getReservationServicesDao().createReservationService(services);
            storage.commitTransaction();
        }catch (Exception e){
            storage.rollbackTransaction();
            e.printStackTrace();
        }finally {
            storage.closeConnection();
        }
    }

    private Map<Integer, Integer> loadSelectedServices(Set<Integer> selectedServices, int idReservation) {
        Map<Integer, Integer> services = new HashMap<>();
        for (Integer service : selectedServices) {
            services.put(idReservation, service);
        }
        return services;
    }

    @Override
    public List<Reservation> loadReservationForToday(LocalDate date) {
        try{
            return storage.getReservationDao().loadReservationForToday(date);
        } finally {
            storage.closeConnection();
        }
    }

    @Override
    public List<Reservation> loadRoomReservationForADate(String idRoom, LocalDate date) {
        try{
            return storage.getReservationDao().loadRoomReservationForADate(idRoom, date);
        } finally {
            storage.closeConnection();
        }
    }

    @Override
    public Reservation getReservation(LocalDate date, String idRoom, LocalTime startTime) {
        try{
            return storage.getReservationDao().getReservation(date, idRoom, startTime);
        } finally {
            storage.closeConnection();
        }
    }
}
