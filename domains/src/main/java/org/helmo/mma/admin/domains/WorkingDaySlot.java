package org.helmo.mma.admin.domains;
import org.helmo.mma.admin.domains.services.IWorkingDaySlot;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * This class creates time slots for a given date
 * It also loads reservations for that date
 */
public class WorkingDaySlot implements IWorkingDaySlot {

    /**
     * This method generates an ordered collection of 30-minute periods,
     * including a start and end time.
     */
    @Override
    public List<Slot> generateSlots(){
        List<Slot> slots = new ArrayList<>();
        LocalTime startTime = LocalTime.of(8, 0);
        int nbSlot = 18;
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
}
