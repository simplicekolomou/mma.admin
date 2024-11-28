package org.helmo.mma.admin.domains.ports;

import org.helmo.mma.admin.domains.ReservationAndServiceDatas;
import org.helmo.mma.admin.domains.ReservationDatas;

/**
 * This interface is used to convert a ReservationAndServiceDatas object to a ReservationDatas object
 */
public interface IReservationDto {

    /**
     * This method maps Event to ReservationDatas.
     * @param reservationAndServiceDatas : the reservationAndServices to be mapped
     * @return : an instance of ReservationDatas
     */
    ReservationDatas reservationToReservationDto(ReservationAndServiceDatas reservationAndServiceDatas);
}
