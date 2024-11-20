package org.helmo.mma.admin.domains.interfacesdao;

import org.helmo.mma.admin.domains.storageservices.ReservationAndService;

import java.util.List;

public interface ReservationServicesDao {
    void createReservationService(int idReservation, int idService);
    //ReservationAndService getReservationService(int idReservation, int idService);
    //List<ReservationAndService> getAllReservationServices();
}
