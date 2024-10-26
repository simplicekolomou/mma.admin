package org.helmo.mma.admin.domains;
import org.helmo.mma.admin.domains.entities.Event;
import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.entities.User;
import org.helmo.mma.admin.domains.exceptions.NotFoundRoomException;
import org.helmo.mma.admin.domains.exceptions.NotFoundUserException;
import org.helmo.mma.admin.domains.exceptions.OccupiedException;
import org.helmo.mma.admin.domains.exceptions.OutOfCapacityException;
import org.helmo.mma.admin.domains.services.ICalendar;
import org.helmo.mma.admin.domains.services.ICalendarRepository;
import org.helmo.mma.admin.domains.services.IEventDTO;

import java.time.LocalTime;
import java.util.Map;

public class ReservationRequest {
    private final AllRooms rooms;
    private final AllUsers users;
    private final ICalendarRepository calendarRepo;
    private final ICalendar calendar;
    private final IEventDTO mapper;
    public ReservationRequest(ICalendar calendar, AllRooms rooms, AllUsers users, ICalendarRepository calendarRepository, IEventDTO mapper){
        this.rooms = rooms;
        this.calendarRepo = calendarRepository;
        this.users = users;
        this.calendar = calendar;
        this.mapper = mapper;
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

        for (Map.Entry<String, Map<Slot, Boolean>> room : calendarMap.entrySet()) {
            if (room.getKey().equals(reservation.idRoom())) {
                return checkRoomAvailabilityForReservation(room.getValue(), reservation.slot());
            }
        }
        return true;
    }

    private boolean checkRoomAvailabilityForReservation(Map<Slot, Boolean> slots, Slot reservationSlot) {
        LocalTime reservationStartTime = reservationSlot.start();
        LocalTime reservationEndTime = reservationSlot.end();

        for (Map.Entry<Slot, Boolean> slot : slots.entrySet()) {
            if (isSlotOverlapping(slot.getKey(), reservationStartTime, reservationEndTime)) {
                if (!slot.getValue() && !isConsecutiveSlot(slot.getKey(), reservationStartTime)) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean isSlotOverlapping(Slot slot, LocalTime start, LocalTime end) {
        return !(slot.end().isBefore(start) || slot.start().isAfter(end));
    }

    private boolean isConsecutiveSlot(Slot slot, LocalTime reservationStartTime) {
        return slot.end().equals(reservationStartTime);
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
        Event event = mapper.reservationToEvent(reservation);
        calendarRepo.addEvent(event);
    }
}
