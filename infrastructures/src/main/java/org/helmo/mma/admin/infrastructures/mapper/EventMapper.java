package org.helmo.mma.admin.infrastructures.mapper;

import org.helmo.mma.admin.domains.*;
import org.helmo.mma.admin.domains.entities.Event;
import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.entities.User;
import org.helmo.mma.admin.domains.services.IEventDTO;

import java.time.LocalDate;

/**
 * This class manages the mapping between reservations, events and vevents.
 */

public class EventMapper implements IEventDTO {
    private final AllUsers users;
    private final AllRooms rooms;

    /**
     * Constructor
     * @param users : an instance of the AllUsers class, which represents the list of all users.
     * @param rooms : an instance of the AllRooms class, which represents the list of all rooms.
     */
    public EventMapper(AllUsers users, AllRooms rooms){
        this.users = users;
        this.rooms = rooms;
    }

    /**
     * This method maps Event to ReservationDatas.
     * @param event : the event to be mapped
     * @return : an instance of ReservationDatas
     */
    @Override
    public ReservationDatas eventToEventDTO(Event event){
        Room findRoom = rooms.getRoomById(event.idRoom());
        User findUser = users.getUserByMatricule(event.matricule());
        String room = findRoom.name();
        int capacity = findRoom.capacity();
        String user = findUser.name() +" ("+findUser.matricule()+", "+findUser.email()+")";
        String description = event.description();
        LocalDate date = event.date();
        Slot slot = new Slot(event.slot().start(), event.slot().end());
        return new ReservationDatas(room, capacity, user, findUser.matricule(), findUser.email(), description, date, slot);
    }

    /**
     * This method maps Reservation to Event.
     * @param reservation : the reservation to be mapped
     * @return : an instance of Event
     */
    @Override
    public Event reservationToEvent(Reservation reservation){
        String email = users.getUserEmail(reservation.matricule());
        String userName = users.getUserByMatricule(reservation.matricule()).name();
        return new Event(reservation.idRoom(), email, userName, reservation.matricule(), reservation.date(), reservation.slot(), reservation.description(), reservation.summary());
    }
}
