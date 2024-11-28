package org.helmo.mma.admin.domains.ports;

import org.helmo.mma.admin.domains.Slot;

import java.time.LocalTime;
import java.util.List;

/**
 * This interface defines the methods to generate time slots.
 */
public interface IWorkingDaySlot {

    /**
     * This method generates an ordered collection of 30-minute periods,
     * including a start and end time.
     */
    List<Slot> generateSlots();

    /**
     * This method generates an ordered collection of 30-minute periods,
     * including a start and end time, between the given start and end times.
     * @param start the start time
     * @param end the end time
     */
    List<Slot> generateSlots(LocalTime start, LocalTime end);
}
