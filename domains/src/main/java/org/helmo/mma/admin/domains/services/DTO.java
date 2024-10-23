package org.helmo.mma.admin.domains.services;

import org.helmo.mma.admin.domains.Reservation;
import org.helmo.mma.admin.domains.dto.EventDTO;
import org.helmo.mma.admin.domains.entities.Event;

public interface DTO {
    EventDTO eventToEventDTO(Event event);
    Event reservationToEvent(Reservation reservation);
}
