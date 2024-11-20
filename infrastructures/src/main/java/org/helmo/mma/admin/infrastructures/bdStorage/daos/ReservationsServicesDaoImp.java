package org.helmo.mma.admin.infrastructures.bdStorage.daos;

import org.helmo.mma.admin.domains.Reservation;
import org.helmo.mma.admin.domains.interfacesDao.ReservationServicesDao;
import org.helmo.mma.admin.domains.services.IReservationService;
import org.helmo.mma.admin.domains.storageServices.ReservationService;

import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class ReservationsServicesDaoImp implements ReservationServicesDao {
    private final Connection connection;

    public ReservationsServicesDaoImp(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void createReservationService(ReservationService reservationService) {

    }

    @Override
    public ReservationService getReservationService(int idReservation, int idService) {
        return null;
    }

    @Override
    public List<ReservationService> getAllReservationServices() {
        return null;
    }
}
