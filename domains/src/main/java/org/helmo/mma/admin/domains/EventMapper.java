package org.helmo.mma.admin.domains;

import org.helmo.mma.admin.domains.entities.Event;
import org.helmo.mma.admin.domains.entities.User;

public class EventMapper {
    private final AllUsers users;
    public EventMapper(AllUsers users){
        this.users = users;
    }
    public Event reservationToEvent(Reservation reservation){
        return new Event(reservation.idRoom(), users.getUserEmail(reservation.matricule()), users.getUserName(reservation.matricule()), reservation.matricule(), reservation.date(), reservation.slot(), reservation.description(), reservation.summary());
    }
}
