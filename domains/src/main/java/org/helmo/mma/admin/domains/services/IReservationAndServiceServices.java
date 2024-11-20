package org.helmo.mma.admin.domains.services;

import org.helmo.mma.admin.domains.entities.ReservationService;

public interface IReservationAndServiceServices {
    void createReservationService(int idReservation, int idService);
    ReservationService getReservationService(int idReservation, int idService);
}
