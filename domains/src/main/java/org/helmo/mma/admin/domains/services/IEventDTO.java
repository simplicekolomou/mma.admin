package org.helmo.mma.admin.domains.services;

import org.helmo.mma.admin.domains.Reservation;
import org.helmo.mma.admin.domains.ReservationDatas;
import org.helmo.mma.admin.domains.entities.Event;

public interface IEventDTO {
    ReservationDatas eventToEventDTO(Event event);
    Event reservationToEvent(Reservation reservation);
}
