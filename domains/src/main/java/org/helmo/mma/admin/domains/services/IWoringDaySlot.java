package org.helmo.mma.admin.domains.services;

import java.time.LocalDate;
import java.util.List;

public interface IWoringDaySlot {
    public void generateSlots();
    public List<List<String>> buildSlotsGrid();
    public LocalDate getDate();
}
