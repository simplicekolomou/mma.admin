package org.helmo.mma.admin.domains.services;

import org.helmo.mma.admin.domains.Slot;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

public interface IWorkingDaySlot {
    List<Slot> generateSlots();
    List<Slot> generateSlots(LocalTime start, LocalTime end);
    //boolean isSlotAvailable(LocalDate date, Slot slot);
}
