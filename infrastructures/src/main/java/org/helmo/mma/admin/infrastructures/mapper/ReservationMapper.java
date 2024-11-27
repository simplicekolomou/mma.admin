package org.helmo.mma.admin.infrastructures.mapper;

import org.helmo.mma.admin.domains.*;
import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.entities.User;
import org.helmo.mma.admin.domains.ports.IReservationDto;
import org.helmo.mma.admin.domains.ports.ReservationServicesDao;
import org.helmo.mma.admin.domains.ports.UserAndRoomDao;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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
    public ReservationMapper(UserAndRoomDao<User> users, UserAndRoomDao<Room> rooms) {
        this.users = users;
        this.rooms = rooms;
    }

    /**
     * This method maps Event to ReservationDatas.
     * @param reservationAndServices : the reservationAndServices to be mapped
     * @return : an instance of ReservationDatas
     */
    @Override
    public ReservationDatas reservationToReservationDto(ReservationAndServiceDatas reservationAndServices){
        Room findRoom = rooms.getById(reservationAndServices.reservation().idRoom());
        User findUser = users.getById(reservationAndServices.reservation().matricule());
        String room = findRoom.name();
        int capacity = findRoom.capacity();
        String user = findUser.name() +" ("+findUser.matricule()+", "+findUser.email()+")";
        String description = reservationAndServices.reservation().description();
        LocalDate date = reservationAndServices.reservation().date();
        List<ServiceDatas> services = reservationAndServices.services();
        Slot slot = new Slot(reservationAndServices.reservation().slot().start(), reservationAndServices.reservation().slot().end());
        return new ReservationDatas(room, capacity, user, findUser.matricule(), findUser.email(), description, date, slot, services);
    }
}
