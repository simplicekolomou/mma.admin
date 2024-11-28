package org.helmo.mma.admin.presentations;

import org.helmo.mma.admin.domains.Proposal;
import org.helmo.mma.admin.domains.ReservationDatas;
import org.helmo.mma.admin.domains.ServiceDatas;
import org.helmo.mma.admin.domains.Slot;
import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.entities.Service;
import org.helmo.mma.admin.domains.ports.IMyCalendar;
import org.helmo.mma.admin.domains.ports.UserAndRoomDao;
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
    private IMyCalendar calendarMock;
    @Mock
    private UserAndRoomDao<Room> roomsMock;
    private PresenterFormatter presenterFormatter;
    private Room room;
    @BeforeEach
    void setUp() {
        calendarMock = mock(IMyCalendar.class);
        roomsMock = mock(UserAndRoomDao.class);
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
        when(roomsMock.getAll()).thenReturn(List.of(room));

        StringBuilder result = presenterFormatter.formatGrid(date);

        assertTrue(result.toString().contains("Salle"));
        assertTrue(result.toString().contains("LC1"));
        assertTrue(result.toString().contains(" X "));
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

    @Test
    void should_return_formatted_services() {
        List<Service> services = List.of(
                new Service(1, "Service 1"),
                new Service(2, "Service 2")
        );

        StringBuilder result = presenterFormatter.formatedService(services);

        assertTrue(result.toString().contains("| 1  | Service 1"));
        assertTrue(result.toString().contains("| 2  | Service 2"));
    }

    @Test
    void should_return_formatted_reservation_when_exists() {
        Room room = new Room("R01", "Room 1", 20);
        when(roomsMock.getById("R01")).thenReturn(room);
        Slot slot = new Slot(LocalTime.of(10, 0), LocalTime.of(11, 0));
        List<ServiceDatas> services = List.of(new ServiceDatas("Service 1"), new ServiceDatas("Service 2"));
        ReservationDatas reservationDatas = new ReservationDatas("Room 1", 20, "Jhon", "A123456","example@gmain.com", "Meeting", LocalDate.of(2024, 11, 3), slot, services);

        StringBuilder result = presenterFormatter.formatReservation(reservationDatas);

        assertTrue(result.toString().contains("Salle : Room 1 (Capacity : 20)"));
        assertTrue(result.toString().contains("Date : 2024-11-03 de 10:00 à 11:00"));
        assertTrue(result.toString().contains("Description : Meeting"));
        assertTrue(result.toString().contains("Services : Service 1, Service 2"));
    }
}