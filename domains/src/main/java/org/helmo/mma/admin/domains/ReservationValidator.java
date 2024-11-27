package org.helmo.mma.admin.domains;
import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.entities.User;
import org.helmo.mma.admin.domains.exceptions.NotFoundRoomException;
import org.helmo.mma.admin.domains.exceptions.NotFoundUserException;
import org.helmo.mma.admin.domains.exceptions.OccupiedException;
import org.helmo.mma.admin.domains.exceptions.OutOfCapacityException;
import org.helmo.mma.admin.domains.ports.IMyCalendar;
import org.helmo.mma.admin.domains.ports.ICalendarRepository;
import org.helmo.mma.admin.domains.ports.IReservationDto;
import org.helmo.mma.admin.domains.ports.UserAndRoomDao;

import java.time.LocalTime;
import java.util.Map;
import java.util.Set;

/**
 * This class validates a reservation request.
 */
public class ReservationValidator {
    private final UserAndRoomDao<Room> rooms;
    private final UserAndRoomDao<User> users;
    private final ICalendarRepository calendarRepo;
    private final IMyCalendar calendar;
    private final IReservationDto mapper;

    /**
     * Constructor
     * @param calendar : the room schedule for today
     * @param rooms : an instance of the AllRooms class, which loads the list of rooms.
     * @param users : an instance of the AllUsers class, which loads the list of users.
     * @param calendarRepository : the calendarRepository, which loads the day's events.
     * @param mapper : the mapper, which maps a reservation to an event prior to storage.
     */
    public ReservationValidator(IMyCalendar calendar, UserAndRoomDao<Room> rooms, UserAndRoomDao<User> users, ICalendarRepository calendarRepository, IReservationDto mapper){
        this.rooms = rooms;
        this.calendarRepo = calendarRepository;
        this.users = users;
        this.calendar = calendar;
        this.mapper = mapper;
    }

    /**
     * This method validates the reservation
     * @param reservation : the reservation to be valideted
     * @return : return true if reservation is valid, false otherwise
     * @throws NotFoundUserException : may throw the NotFoundUserException if the user does not exist.
     * @throws NotFoundRoomException : may throw the NotFoundUserException if the room does not exist.
     * @throws OutOfCapacityException : may throw OutOfCapacityException if the room does not have sufficient capacity
     * @throws OccupiedException : may throw OccupiedException if the room is occupied
     */
    public boolean isValidReservation(Reservation reservation) throws NotFoundUserException, NotFoundRoomException, OutOfCapacityException, OccupiedException {
        isExistingUser(reservation);
        isExistingRoom(reservation);
        isCapacitySufficient(reservation.idRoom(), reservation.nbPersonne());
        if(!isRoomAvailable(reservation)){
            throw new OccupiedException("Crénau déjà occupé");
        }
        return true;
    }

    private boolean isRoomAvailable(Reservation reservation) {
        Map<String, Map<Slot, Boolean>> calendarMap = calendar.buildCalendar(reservation.date(), rooms.getAll());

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


    private boolean isExistingUser(Reservation reservation) throws NotFoundUserException {
        User user = users.getById(reservation.matricule());
        if(user != null){
            return true;
        }
        throw new NotFoundUserException("Utilisateur inconnu");
    }

    private boolean isExistingRoom(Reservation reservation) throws NotFoundRoomException {
        Room room = rooms.getById(reservation.idRoom());
        if(room != null){
            return true;
        }
        throw new NotFoundRoomException("Salle inconnue");
    }

    /**
     * This method checks whether the room has sufficient capacity.
     * @param idRoom : room's id
     * @param nbPersonne : number of participants
     * @return : returns true if the room has sufficient capacity, false otherwise.
     */
    public boolean isCapacitySufficient(String idRoom, int nbPersonne) throws OutOfCapacityException {
        Room room = rooms.getById(idRoom);
        if (room.capacity() >= nbPersonne) {
            return true;
        }
        throw new OutOfCapacityException("Capacité insuffisante");
    }

    /**
     * This method add a reservation
     * @param reservation : the reservation to be add
     */
    public void addReservation(Reservation reservation, Set<Integer> selectedServices) throws OccupiedException {
        calendarRepo.addReservationAndServices(reservation, selectedServices);
    }
}
