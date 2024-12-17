package org.helmo.mma.admin.domains;

import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.ports.ICalendarRepository;
import org.helmo.mma.admin.domains.ports.IMyCalendar;
import org.helmo.mma.admin.domains.ports.IWorkingDaySlot;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * This class represents a one-day calendar.
 */

public class MyCalendar implements IMyCalendar {
    private final IWorkingDaySlot workingDaySlot;
    private final ICalendarRepository repository;

    /**
     * Constructor
     * @param workingDaySlot : the working day slot
     * @param repository : calendar repository. It loads all the events in the .ics file.
     */
    public MyCalendar(IWorkingDaySlot workingDaySlot, ICalendarRepository repository) {
        this.workingDaySlot = workingDaySlot;
        this.repository = repository;
    }
    @Override
    public Map<String, Map<Slot, Boolean>> buildCalendar(LocalDate date, List<Room> rooms) {
        Map<String, Map<Slot, Boolean>> calendar = new HashMap<>();
        List<Slot> slots = workingDaySlot.generateSlots();

        // Charger toutes les réservations une seule fois
        Map<String, List<Reservation>> reservationsByRoom = loadReservationByRoom(rooms, date);

        for (Room room : rooms) {
            Map<Slot, Boolean> availabilities = new HashMap<>();
            for (Slot slot:slots){
                availabilities.put(slot, isRoomsAvailable(room.idRoom(), date, slot, reservationsByRoom.get(room.idRoom())));
            }
            calendar.put(room.idRoom(), availabilities);
        }
        return calendar;
    }

    @Override
    public Map<String, List<Reservation>> loadReservationByRoom(List<Room> rooms, LocalDate date) {
        // Charger toutes les réservations une seule fois
        Map<String, List<Reservation>> reservationsByRoom = new HashMap<>();
        for (Room room : rooms) {
            reservationsByRoom.put(room.idRoom(), repository.loadRoomReservationForADate(room.idRoom(), date));
        }
        return reservationsByRoom;
    }

    @Override
    public boolean isRoomsAvailable(String idRoom, LocalDate date, Slot slot, List<Reservation> reservations) {
        for (Reservation reservation : reservations) {
            // Vérifier si l'événement est à la même date et dans la même salle
            if (reservation.date().equals(date) && reservation.idRoom().equals(idRoom)) {
                // Vérifier si les créneaux se chevauchent
                List<Slot> reservationSlot = workingDaySlot.generateSlots(slot.start(), slot.end());
                boolean isOverlapping = isOverlapping(reservationSlot, reservation);
                // Si un chevauchement est trouvé, la salle n'est pas disponible
                if (isOverlapping) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean isOverlapping(List<Slot> reservationSlot, Reservation reservation) {
        for (Slot slot : reservationSlot) {
            if (reservation.slot().start().isBefore(slot.end()) && slot.start().isBefore(reservation.slot().end())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public ReservationAndServiceDatas searchReservation(LocalDate date, String idRoom, LocalTime startTime) {
        return repository.getReservationAndServices(date, idRoom, startTime);
    }

   @Override
   public List<Slot> getSlots() {
       return new ArrayList<>(workingDaySlot.generateSlots());
   }
}
