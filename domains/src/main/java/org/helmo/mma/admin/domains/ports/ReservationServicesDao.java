package org.helmo.mma.admin.domains.ports;

import org.helmo.mma.admin.domains.services.ReservationAndService;

import java.util.Map;

public interface ReservationServicesDao {
    void createReservationService(Map<Integer, Integer> services);
    ReservationAndService getReservationService(int idReservation, int idService);
}
