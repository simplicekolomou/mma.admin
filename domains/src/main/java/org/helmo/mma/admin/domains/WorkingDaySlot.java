package org.helmo.mma.admin.domains;

import org.helmo.mma.admin.domains.entities.Event;
import org.helmo.mma.admin.domains.services.IWorkingDaySlot;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * This class creates time slots for a given date
 * It also loads reservations for that date
 */
public class WorkingDaySlot implements IWorkingDaySlot {
    private final List<Event> events;
    private final int nbSlot = 18;

    /**
     * Constructor
     *
     * @param events : a list of all events/bookings in all rooms for the given date
     */
    public WorkingDaySlot(List<Event> events){
        this.events = events;
    }

    /**
     * This method generates an ordered collection of 30-minute periods,
     * including a start and end time.
     */
    @Override
    public List<Slot> generateSlots(){
        List<Slot> slots = new ArrayList<>();
        LocalTime startTime = LocalTime.of(8, 0);
        for(int i = 0; i < nbSlot; i++){
            LocalTime endTime = startTime.plusMinutes(30);
            slots.add(new Slot(startTime, endTime));
            startTime = endTime;
        }
        return slots;
    }

    @Override
    public List<Slot> generateSlots(LocalTime start, LocalTime end){
        List<Slot> slots = new ArrayList<>();
        // Tant que l'heure de début est avant l'heure de fin
        LocalTime currentStart = start;
        while (currentStart.isBefore(end)) {
            LocalTime currentEnd = currentStart.plusMinutes(30);
            if (currentEnd.isAfter(end)) {
                currentEnd = end;
            }
            slots.add(new Slot(currentStart, currentEnd));
            currentStart = currentEnd;
        }
        return slots;
    }

    /*private String formatSlot(Slot slot) {
        String timeString = slot.start().toString().substring(0, 5);
        String hour = timeString.substring(0, 2);
        String minute = timeString.substring(3, 5);

        if (minute.equals("00")) {
            return hour + "h";
        } else {
            return hour + "h30";
        }
    }*/

    /*@Override
    public boolean isSlotAvailable(LocalDate date, Slot slot) {
        for (Event event : events) {
            if (event.date().equals(date) && slot.start().equals(event.slot().start()) || slot.end().equals(event.slot().end())) {
                return false;
            }
        }
        return true;
    }*/
}
