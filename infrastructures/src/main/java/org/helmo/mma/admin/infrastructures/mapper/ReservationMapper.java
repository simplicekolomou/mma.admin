package org.helmo.mma.admin.infrastructures.mapper;

import org.helmo.mma.admin.domains.*;
import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.entities.User;
import org.helmo.mma.admin.domains.ports.IReservationDto;
import org.helmo.mma.admin.domains.ports.UserAndRoomDao;

import java.time.LocalDate;

/**
 * This class manages the mapping between reservations, events and vevents.
 */

public class ReservationMapper implements IReservationDto {
    private final UserAndRoomDao<User> users;
    private final UserAndRoomDao<Room> rooms;

    /**
     * Constructor
     * @param users : an instance of the AllUsers class, which represents the list of all users.
     * @param rooms : an instance of the AllRooms class, which represents the list of all rooms.
     */
    public ReservationMapper(UserAndRoomDao<User> users, UserAndRoomDao<Room> rooms){
        this.users = users;
        this.rooms = rooms;
    }

    /**
     * This method maps Event to ReservationDatas.
     * @param reservation : the reservation to be mapped
     * @return : an instance of ReservationDatas
     */
    @Override
    public ReservationDatas ReservationToReservationDto(Reservation reservation){
        Room findRoom = rooms.getById(reservation.idRoom());
        User findUser = users.getById(reservation.matricule());
        String room = findRoom.name();
        int capacity = findRoom.capacity();
        String user = findUser.name() +" ("+findUser.matricule()+", "+findUser.email()+")";
        String description = reservation.description();
        LocalDate date = reservation.date();
        Slot slot = new Slot(reservation.slot().start(), reservation.slot().end());
        return new ReservationDatas(room, capacity, user, findUser.matricule(), findUser.email(), description, date, slot);
    }

    /**
     * This method maps Reservation to Event.
     * @param reservation : the reservation to be mapped
     * @return : an instance of Event
     */
    /*public Reservation reservationToEvent(Reservation reservation){
        String email = users.getUserEmail(reservation.matricule());
        String userName = users.getUserByMatricule(reservation.matricule()).name();
        return new Reservation(reservation.idRoom(), email, userName, reservation.matricule(), reservation.date(), reservation.slot(), reservation.description());
    }*/
}
