package org.helmo.mma.admin.domains.interfacesDao;

import org.helmo.mma.admin.domains.storageServices.ReservationService;

import java.util.List;

public interface ReservationServicesDao {
    void createReservationService(ReservationService reservationService);
    ReservationService getReservationService(int idReservation, int idService);
    List<ReservationService> getAllReservationServices();
}
