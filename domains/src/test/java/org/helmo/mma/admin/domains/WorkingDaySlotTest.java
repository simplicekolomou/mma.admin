package org.helmo.mma.admin.domains;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WorkingDaySlotTest {
    private WorkingDaySlot workingDaySlot;
    @BeforeEach
    void setUp() {
        workingDaySlot = new WorkingDaySlot();
    }

    @Test
    void should_return_18_slots_of_30Minutes() {
        // Génère les créneaux horaires de la journée
        List<Slot> slots = workingDaySlot.generateSlots();

        // Vérifie le nombre de créneaux et la durée de chaque créneau
        assertEquals(18, slots.size());
        assertEquals(LocalTime.of(8, 0), slots.get(0).start());
        assertEquals(LocalTime.of(16, 30), slots.get(17).start());
    }

    @Test
    void should_return_correct_slots_when_slot_customStartAndEnd() {
        // Création de créneaux avec une heure de début et de fin personnalisée
        LocalTime start = LocalTime.of(9, 0);
        LocalTime end = LocalTime.of(11, 0);
        List<Slot> slots = workingDaySlot.generateSlots(start, end);

        // Vérifie le nombre de créneaux et les heures
        assertEquals(4, slots.size());
        assertEquals(LocalTime.of(9, 0), slots.get(0).start());
        assertEquals(LocalTime.of(10, 30), slots.get(3).start());
        assertEquals(LocalTime.of(11, 0), slots.get(3).end());
    }
}