package org.helmo.mma.admin.domains;

import org.helmo.mma.admin.domains.entities.Event;
import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.services.ICalendarRepository;
import org.helmo.mma.admin.domains.services.IWorkingDaySlot;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Calendar implements org.helmo.mma.admin.domains.services.ICalendar {
    private final IWorkingDaySlot workingDaySlot;
    private final ICalendarRepository repository;
    public Calendar(IWorkingDaySlot workingDaySlot, ICalendarRepository repository) {
        this.workingDaySlot = workingDaySlot;
        this.repository = repository;
    }

    @Override
    public Map<String, Map<Slot, Boolean>> buildCalendar(LocalDate date, List<Room> rooms) {
        Map<String, Map<Slot, Boolean>> calendar = new HashMap<>();
        List<Slot> slots = workingDaySlot.generateSlots();
        for (Room room : rooms) {
            Map<Slot, Boolean> availabilities = new HashMap<>();
            for (Slot slot:slots){
                availabilities.put(slot, isRoomsAvailable(room.idRoom(), date, slot));
            }
            calendar.put(room.idRoom(), availabilities);
        }
        return calendar;
    }

    private boolean isRoomsAvailable(String idRoom, LocalDate date, Slot slot) {
        for (Event event : repository.loadRoomEventForADate(idRoom, date)) {
            // Vérifier si l'événement est à la même date et dans la même salle
            if (event.date().equals(date) && event.idRoom().equals(idRoom)) {
                // Vérifier si les créneaux se chevauchent
                List<Slot> enventSlots = workingDaySlot.generateSlots(slot.start(), slot.end());
                boolean isOverlapping = isOverlapping(enventSlots, event);
                // Si un chevauchement est trouvé, la salle n'est pas disponible
                if (isOverlapping) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean isOverlapping(List<Slot> eventSlots, Event event) {
        for (Slot slot : eventSlots) {
            if (event.slot().start().isBefore(slot.end()) && slot.start().isBefore(event.slot().end())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Event checkReservation(LocalDate date, String idRoom, Slot slot){
        return repository.getEvent(date, idRoom, slot);
    }

   @Override
   public List<Slot> getSlots(){
        return new ArrayList<>(workingDaySlot.generateSlots());
   }
}
