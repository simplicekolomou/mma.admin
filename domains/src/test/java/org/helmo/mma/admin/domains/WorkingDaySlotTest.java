package org.helmo.mma.admin.domains;

import org.helmo.mma.admin.domains.entities.Event;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class WorkingDaySlotTest {
    @Mock
    private Event mockEvent;

    private List<Event> events;
    private WorkingDaySlot workingDaySlot;
    @BeforeEach
    void setUp() {
        events = Collections.singletonList(mockEvent);
        workingDaySlot = new WorkingDaySlot(events);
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