package org.helmo.mma.admin.domains;

import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.ports.ICalendarRepository;
import org.helmo.mma.admin.domains.ports.IWorkingDaySlot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MyCalendarTest {
    @Mock
    private IWorkingDaySlot workingDaySlotMock;
    @Mock
    private ICalendarRepository repositoryMock;
    private MyCalendar calendar;
    private LocalDate date;
    private Room room;
    private Slot slot;
    private Reservation reservation;
    private ReservationAndServiceDatas reservationAndServiceDatas;

    @BeforeEach
    void setUp() {
        workingDaySlotMock = mock(IWorkingDaySlot.class);
        repositoryMock = mock(ICalendarRepository.class);
        calendar = new MyCalendar(workingDaySlotMock, repositoryMock);
        date = LocalDate.now();
        room = new Room("Room1", "Meeting Room", 10);
        slot = new Slot(LocalTime.of(9, 0), LocalTime.of(9, 30));
        reservation = new Reservation(room.idRoom(), "", date, new Slot(slot.start(), slot.end()), "Meeting", 5);
        reservationAndServiceDatas = new ReservationAndServiceDatas(reservation, Collections.emptyList());
    }

    @Test
    void should_build_calendar_and_return_availabilityMap() {
        // Préparation des slots de travail
        List<Slot> slots = Collections.singletonList(slot);
        when(workingDaySlotMock.generateSlots()).thenReturn(slots);

        // Préparation des salles
        List<Room> rooms = Collections.singletonList(room);

        // Simulation de disponibilité de la salle
        when(repositoryMock.loadRoomReservationForADate(anyString(), any())).thenReturn(Collections.emptyList());

        Map<String, Map<Slot, Boolean>> calendarMap = calendar.buildCalendar(date, rooms);

        assertTrue(calendarMap.containsKey(room.idRoom()));
        assertTrue(calendarMap.get(room.idRoom()).containsKey(slot));
        assertTrue(calendarMap.get(room.idRoom()).get(slot));
    }

    @Test
    void should_return_true_when_no_events_overlaps() {
        when(repositoryMock.loadRoomReservationForADate(room.idRoom(), date)).thenReturn(Collections.emptyList());

        boolean isAvailable = calendar.isRoomsAvailable(room.idRoom(), date, slot, Collections.emptyList());

        assertTrue(isAvailable);
    }

    @Test
    void should_return_false_when_events_overlaps() {
        // Simulation du comportement de loadRoomEventForADate pour retourner l'événement en question
        when(repositoryMock.loadRoomReservationForADate(room.idRoom(), date))
                .thenReturn(Collections.singletonList(reservation));

        // Simulation de generateSlots pour qu'il retourne des créneaux incluant celui du slot de test
        List<Slot> overlappingSlots = Collections.singletonList(slot);
        when(workingDaySlotMock.generateSlots(slot.start(), slot.end()))
                .thenReturn(overlappingSlots);

        // Vérifier la disponibilité maintenant
        boolean isAvailable = calendar.isRoomsAvailable(room.idRoom(), date, slot, Collections.singletonList(reservation));

        assertFalse(isAvailable);
    }

    @Test
    void should_return_reservation_when_exists() {
        when(repositoryMock.getReservationAndServices(date, room.idRoom(), LocalTime.of(9, 0))).thenReturn(reservationAndServiceDatas);

        ReservationAndServiceDatas result = calendar.searchReservation(date, room.idRoom(), LocalTime.of(9, 0));

        assertEquals(reservationAndServiceDatas, result);
    }
    @Test
    void should_return_null_when_not_exists() {
        when(repositoryMock.getReservationAndServices(date, room.idRoom(), LocalTime.of(9, 0))).thenReturn(null);

        ReservationAndServiceDatas result = calendar.searchReservation(date, room.idRoom(), LocalTime.of(9, 0));

        assertNull(result);
    }

    @Test
    void should_return_true_when_no_event_for_room_and_date() {
        // Aucune réservation pour cette salle et cette date
        when(repositoryMock.loadRoomReservationForADate(room.idRoom(), date)).thenReturn(new ArrayList<>());

        // La salle doit être disponible
        boolean isAvailable = calendar.isRoomsAvailable(room.idRoom(), date, slot, new ArrayList<>());

        assertTrue(isAvailable);
    }

    @Test
    void should_true_when_event_is_for_differnt_room() {
        // Création d'un événement dans une autre salle
        Reservation differentRoomEvent = new Reservation(
                "differentRoomId",
                "example@gmail.com",
                date,
                new Slot(slot.start(), slot.end()),
                "",
                5
        );
        when(repositoryMock.loadRoomReservationForADate(anyString(), any())).thenReturn(List.of(differentRoomEvent));

        // La salle doit être disponible car l'événement est dans une autre salle
        boolean isAvailable = calendar.isRoomsAvailable(room.idRoom(), date, slot, List.of(differentRoomEvent));

        assertTrue(isAvailable);
    }

    @Test
    void should_return_true_when_event_slots_do_not_overlap() {
        // Création d'un événement sans chevauchement avec le créneau testé
        Reservation nonOverlappingEvent = new Reservation(
            room.idRoom(),
            "example@gmail.com",
            date,
            new Slot(slot.end().plusMinutes(1), slot.end().plusHours(1)),
            "Non-overlapping Meeting",
            5
        );
        when(repositoryMock.loadRoomReservationForADate(room.idRoom(), date)).thenReturn(List.of(nonOverlappingEvent));

        // Simulation pour les créneaux générés (aucun chevauchement avec nonOverlappingEvent)
        when(workingDaySlotMock.generateSlots(slot.start(), slot.end())).thenReturn(List.of(slot));

        // La salle doit être disponible car les créneaux ne se chevauchent pas
        boolean isAvailable = calendar.isRoomsAvailable(room.idRoom(), date, slot, Collections.singletonList(nonOverlappingEvent));

        assertTrue(isAvailable);
    }

    @Test
    void should_return_list_of_generated_slots() {
        List<Slot> slots = Collections.singletonList(slot);
        when(workingDaySlotMock.generateSlots()).thenReturn(slots);

        List<Slot> result = calendar.getSlots();

        assertEquals(slots, result);
        assertNotSame(slots, result);
    }
}