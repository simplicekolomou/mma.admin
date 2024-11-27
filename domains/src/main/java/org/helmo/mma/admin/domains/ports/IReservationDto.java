package org.helmo.mma.admin.domains.ports;

import org.helmo.mma.admin.domains.ReservationAndServiceDatas;
import org.helmo.mma.admin.domains.ReservationDatas;
import org.helmo.mma.admin.domains.ServiceDatas;
import org.helmo.mma.admin.domains.entities.Reservation;

public interface IReservationDto {
    ReservationDatas reservationToReservationDto(ReservationAndServiceDatas reservationAndServiceDatas);
}
