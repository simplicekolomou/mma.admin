package org.helmo.mma.admin.domains.services;

import org.helmo.mma.admin.domains.Event;

import java.time.LocalDate;
import java.util.List;

public interface IWoringDaySlot {
    public void generateSlots();
    public List<List<String>> buildSlotsGrid();
    public void buildRoomsAvailabilities(List<List<String>> availabilityGrid, LocalDate date, List<Event> events);
    public LocalDate getDate();
}
