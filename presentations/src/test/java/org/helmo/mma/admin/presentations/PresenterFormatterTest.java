package org.helmo.mma.admin.presentations;

import org.helmo.mma.admin.domains.AllRooms;
import org.helmo.mma.admin.domains.Proposal;
import org.helmo.mma.admin.domains.ReservationDatas;
import org.helmo.mma.admin.domains.Slot;
import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.services.ICalendar;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PresenterFormatterTest {
    @Mock
    private ICalendar calendarMock;
    @Mock
    private AllRooms roomsMock;
    private PresenterFormatter presenterFormatter;
    private Room room;
    @BeforeEach
    void setUp() {
        calendarMock = mock(ICalendar.class);
        roomsMock = mock(AllRooms.class);
        presenterFormatter = new PresenterFormatter(calendarMock, roomsMock);
        room = new Room("LC2", "Mezza", 20);
    }

    @Test
    void should_return_formattedGrid_for_given_date() {
        String date = "2024-10-30";
        Map<String, Map<Slot, Boolean>> gridData = new HashMap<>();
        Slot slot1 = new Slot(LocalTime.of(8, 0), LocalTime.of(8, 30));
        Slot slot2 = new Slot(LocalTime.of(8, 30), LocalTime.of(9, 0));

        Map<Slot, Boolean> roomAvailability = new HashMap<>();
        roomAvailability.put(slot1, true);
        roomAvailability.put(slot2, false);

        gridData.put("LC1", roomAvailability);

        when(calendarMock.buildCalendar(any(LocalDate.class), anyList())).thenReturn(gridData);
        when(calendarMock.getSlots()).thenReturn(List.of(slot1, slot2));
        when(roomsMock.getRooms()).thenReturn(List.of(room));

        StringBuilder result = presenterFormatter.formatGrid(date);

        assertTrue(result.toString().contains("Salle"));
        assertTrue(result.toString().contains("LC1"));
        assertTrue(result.toString().contains("  X "));
    }

    @Test
    void should_return_formatedProposals_list() {
        Proposal proposal1 = new Proposal("LC1", LocalDate.now(), new Slot(LocalTime.of(10, 0), LocalTime.of(10, 30)), 0.6);
        Proposal proposal2 = new Proposal("LC2", LocalDate.now(), new Slot(LocalTime.of(11, 0), LocalTime.of(11, 30)), 0.8);

        StringBuilder result = presenterFormatter.formatedProposals(List.of(proposal1, proposal2));

        assertTrue(result.toString().contains("LC1"));
        assertTrue(result.toString().contains("10 h"));
        assertTrue(result.toString().contains("11 h"));
    }

    @Test
    void should_parse_date_correctl() {
        LocalDate result = presenterFormatter.formatedDate("2024-10-30");

        assertEquals(LocalDate.of(2024, 10, 30), result);
    }
}