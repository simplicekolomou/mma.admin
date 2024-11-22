package org.helmo.mma.admin.domains.ports;

import org.helmo.mma.admin.domains.ReservationDatas;
import org.helmo.mma.admin.domains.entities.Reservation;

public interface IReservationDto {
    ReservationDatas ReservationToReservationDto(Reservation event);
    //Reservation reservationToEvent(Reservation reservation);
}
