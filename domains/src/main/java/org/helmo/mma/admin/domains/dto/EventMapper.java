package org.helmo.mma.admin.domains.dto;

import org.helmo.mma.admin.domains.AllRooms;
import org.helmo.mma.admin.domains.AllUsers;
import org.helmo.mma.admin.domains.Reservation;
import org.helmo.mma.admin.domains.entities.Event;
import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.entities.User;
import org.helmo.mma.admin.domains.services.DTO;

import java.time.format.DateTimeFormatter;

public class EventMapper implements DTO {
    private final AllUsers users;
    private final AllRooms rooms;
    public EventMapper(AllUsers users, AllRooms rooms){
        this.users = users;
        this.rooms = rooms;
    }
    @Override
    public EventDTO eventToEventDTO(Event event){
        DateTimeFormatter hourFormatter = DateTimeFormatter.ofPattern("H'h'mm");
        Room findRoom = rooms.getRoomById(event.idRoom());
        User findUser = users.getUserByMatricule(event.matricule());
        String room = findRoom.name() + " (Cap. "+findRoom.capacity()+")";
        String user = findUser.name() +" ("+findUser.matricule()+", "+findUser.email()+")";
        String description = event.description();
        String date = event.date()+", "+event.slot().start().format(hourFormatter)+" à "+ event.slot().end().format(hourFormatter);
        return new EventDTO(room, user, description, date);
    }

    public Event reservationToEvent(Reservation reservation){
        String email = users.getUserEmail(reservation.matricule());
        String userName = users.getUserByMatricule(reservation.matricule()).name();
        return new Event(reservation.idRoom(), email, userName, reservation.matricule(), reservation.date(), reservation.slot(), reservation.description(), reservation.summary());
    }
}
