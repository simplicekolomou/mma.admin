package org.helmo.mma.admin.domains;

import org.helmo.mma.admin.domains.dto.EventMapper;
import org.helmo.mma.admin.domains.entities.Event;
import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.entities.User;
import org.helmo.mma.admin.domains.exceptions.NotFoundRoomException;
import org.helmo.mma.admin.domains.exceptions.NotFoundUserException;
import org.helmo.mma.admin.domains.exceptions.OccupiedException;
import org.helmo.mma.admin.domains.exceptions.OutOfCapacityException;
import org.helmo.mma.admin.domains.services.ICalendar;
import org.helmo.mma.admin.domains.services.ICalendarRepository;

import java.time.LocalTime;
import java.util.Map;

public class ReservationRequest {
    private final AllRooms rooms;
    private final AllUsers users;
    private final ICalendarRepository calendarRepo;
    private final ICalendar calendar;
    public ReservationRequest(ICalendar calendar, AllRooms rooms, AllUsers users, ICalendarRepository calendarRepository){
        this.rooms = rooms;
        this.calendarRepo = calendarRepository;
        this.users = users;
        this.calendar = calendar;
    }

    public boolean isValidReservation(Reservation reservation) throws NotFoundUserException, NotFoundRoomException, OutOfCapacityException, OccupiedException {
        if(!isUserExists(reservation)){
            throw new NotFoundUserException("Matricule inconnu");
        }
        if(!isRoomExists(reservation)){
            throw new NotFoundRoomException("Salle inconnue");
        }
        if(!isCapacitySufficient(reservation.idRoom(), reservation.nbPersonne())){
            throw new OutOfCapacityException("Capacité insuffisante");
        }
        if(!isRoomAvailable(reservation)){
            throw new OccupiedException("Crénau déjà occupé");
        }
        return true;
    }

    private boolean isRoomAvailable(Reservation reservation) {
        Map<String, Map<Slot, Boolean>> calendarMap = calendar.buildCalendar(reservation.date(), rooms.getRooms());
        for(Map.Entry<String, Map<Slot, Boolean>> room:calendarMap.entrySet()){
            String idRoom = room.getKey();
            if(idRoom.equals(reservation.idRoom())){
                LocalTime reservationStartTime = reservation.slot().start();
                LocalTime reservationEndTime = reservation.slot().end();
                Map<Slot, Boolean> slots = room.getValue();
                for(Map.Entry<Slot, Boolean> slot:slots.entrySet()){
                    Slot currentSlot = slot.getKey();
                    boolean isAvailable = slot.getValue();

                    if (!(currentSlot.end().isBefore(reservationStartTime) || currentSlot.start().isAfter(reservationEndTime))) {
                        // Si le créneau est déjà réservé, la salle n'est pas disponible
                        if (!isAvailable) {
                            return false;
                        }
                    }
                }
            }
        }
        return true;
    }

    private boolean isUserExists(Reservation reservation){
        for(User user:users.getUsers()){
            if(user.matricule().equals(reservation.matricule())){
                return true;
            }
        }
        return false;
    }

    private boolean isRoomExists(Reservation reservation){
        for(Room room:rooms.getRooms()){
            if(room.idRoom().equals(reservation.idRoom())){
                return true;
            }
        }
        return false;
    }

    public boolean isCapacitySufficient(String idRoom, int nbPersonne){
        Room room = rooms.getRoomById(idRoom);
        return room.capacity() >= nbPersonne;
    }

    public void addReservation(Reservation reservation) {
        EventMapper eventMapper = new EventMapper(users, rooms);
        Event event = eventMapper.reservationToEvent(reservation);
        calendarRepo.addEvent(event);
    }
}
