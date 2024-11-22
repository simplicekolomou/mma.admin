package org.helmo.mma.admin.domains.ports;

import org.helmo.mma.admin.domains.Slot;

import java.time.LocalTime;
import java.util.List;

public interface IWorkingDaySlot {
    List<Slot> generateSlots();
    List<Slot> generateSlots(LocalTime start, LocalTime end);
    //boolean isSlotAvailable(LocalDate date, Slot slot);
}
