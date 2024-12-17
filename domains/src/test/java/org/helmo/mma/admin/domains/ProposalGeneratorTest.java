package org.helmo.mma.admin.domains;

import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.ports.IMyCalendar;
import org.helmo.mma.admin.domains.ports.IWorkingDaySlot;
import org.helmo.mma.admin.domains.ports.UserAndRoomDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.lang.reflect.Method;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProposalGeneratorTest {
    @Mock
    private IMyCalendar calendarMock;
    @Mock
    private UserAndRoomDao<Room> roomsMock;
    @Mock
    private IWorkingDaySlot workingDaySlotMock;
    private ProposalGenerator generator;
    private Room room1;
    private Room room2;
    private LocalDate requestedDate;
    private Slot slot1, slot2;

    @BeforeEach
    void setUp() {
        calendarMock = mock(IMyCalendar.class);
        roomsMock = mock(UserAndRoomDao.class);
        workingDaySlotMock = mock(IWorkingDaySlot.class);
        generator = new ProposalGenerator(calendarMock, workingDaySlotMock, roomsMock);

        room1 = new Room("LC1", "Room1", 10);
        room2 = new Room("LC2", "Room2", 5);
        requestedDate = LocalDate.of(2024, 10, 25);
        slot1 = new Slot(LocalTime.of(8, 0), LocalTime.of(8, 30));
        slot2 = new Slot(LocalTime.of(8, 30), LocalTime.of(9, 0));
    }

    @Test
    void should_return_rooms_with_enough_capacity () throws Exception {
        when(roomsMock.getAll()).thenReturn(Arrays.asList(room1, room2));

        // Accéder à la méthode privée avec la réflexion
        Method method = ProposalGenerator.class.getDeclaredMethod("sufficientCapacities", int.class);
        method.setAccessible(true);

        List<Room> result = (List<Room>) method.invoke(generator, 8);

        assertEquals(1, result.size());
        assertTrue(result.contains(room1));
    }

    @Test
    void should_generate_correct_proposals() {
        // Configuration des mocks pour les salles disponibles et leur capacité
        when(roomsMock.getAll()).thenReturn(Collections.singletonList(room1));

        // Mocks pour générer des créneaux horaires disponibles
        Slot slot1 = new Slot(LocalTime.of(9, 0), LocalTime.of(9, 30));
        Slot slot2 = new Slot(LocalTime.of(9, 30), LocalTime.of(10, 0));
        when(workingDaySlotMock.generateSlots()).thenReturn(Arrays.asList(slot1, slot2));
        when(calendarMock.loadReservationByRoom(List.of(room1, room2), requestedDate)).thenReturn(Collections.emptyMap());
        // Mocks pour la disponibilité des créneaux
        when(calendarMock.isRoomsAvailable(room1.idRoom(), requestedDate, slot1, calendarMock.loadReservationByRoom(List.of(room1, room2), requestedDate).get(room1.idRoom()))).thenReturn(true);
        when(calendarMock.isRoomsAvailable(room1.idRoom(), requestedDate, slot2, calendarMock.loadReservationByRoom(List.of(room1, room2), requestedDate).get(room1.idRoom()))).thenReturn(true);
        // Appel de la méthode à tester
        List<Proposal> proposals = generator.generateProposals(5, requestedDate, Duration.ofMinutes(60));

        // Vérifications
        assertEquals(1, proposals.size());
        assertEquals("LC1", proposals.get(0).idRoom());
        assertEquals(requestedDate, proposals.get(0).date());
        assertEquals(new Slot(LocalTime.of(9, 0), LocalTime.of(10, 0)), proposals.get(0).slot());
    }

    @Test
    void should_return_correct_number_of_slots() {
        assertEquals(2, generator.numberOfSlots(Duration.ofMinutes(60)));
        assertEquals(3, generator.numberOfSlots(Duration.ofMinutes(90)));
    }
    @Test
    void should_return_correct_proposals() {
        // Mock des salles
        when(roomsMock.getAll()).thenReturn(Collections.singletonList(room1));

        // Ajout d'un créneau qui commence à 9h00
        Slot slot3 = new Slot(LocalTime.of(9, 0), LocalTime.of(10, 0));
        when(workingDaySlotMock.generateSlots()).thenReturn(Arrays.asList(slot1, slot2, slot3));

        // Mock de la disponibilité des salles
        when(calendarMock.isRoomsAvailable(room1.idRoom(), requestedDate, slot1, calendarMock.loadReservationByRoom(List.of(room1, room2), requestedDate).get(room1.idRoom()))).thenReturn(true);
        when(calendarMock.isRoomsAvailable(room1.idRoom(), requestedDate, slot2, calendarMock.loadReservationByRoom(List.of(room1, room2), requestedDate).get(room1.idRoom()))).thenReturn(true);
        when(calendarMock.isRoomsAvailable(room1.idRoom(), requestedDate, slot3, calendarMock.loadReservationByRoom(List.of(room1, room2), requestedDate).get(room1.idRoom()))).thenReturn(true);
        // Génération des propositions
        List<Proposal> proposals = generator.generateProposals(5, requestedDate, Duration.ofMinutes(60));

        // Vérifications
        assertEquals(1, proposals.size());
        assertEquals("LC1", proposals.get(0).idRoom());
        assertEquals(requestedDate, proposals.get(0).date());

        // Ici, on attend le créneau de 60 minutes qui commence à 9h00
        assertEquals(new Slot(LocalTime.of(8, 0), LocalTime.of(10, 0)), proposals.get(0).slot());
    }

    @Test
    void should_return_high_score_for_optimal_conditions() {
        ProposalRequest request = new ProposalRequest(requestedDate, Duration.ofHours(1), 10, room1.capacity());
        double score = generator.calculateScore( request, requestedDate, Duration.ofHours(1));

        assertTrue(score > 0.9);
    }

    @Test
    void should_decrease_for_lower_capacity() {
        ProposalRequest request1 = new ProposalRequest(requestedDate, Duration.ofHours(1), 10, room1.capacity());
        ProposalRequest request2 = new ProposalRequest(requestedDate, Duration.ofHours(1), 10, room2.capacity());
        double score1 = generator.calculateScore(request1, requestedDate, Duration.ofHours(1));
        double score2 = generator.calculateScore(request2, requestedDate, Duration.ofHours(1));

        assertTrue(score2 < score1);
    }

    @Test
    void should_decrease_for_non_optimal_duration() {
        ProposalRequest request1 = new ProposalRequest(requestedDate, Duration.ofHours(1), 10, room1.capacity());
        ProposalRequest request2 = new ProposalRequest(requestedDate, Duration.ofMinutes(30), 10, room1.capacity());
        double score1 = generator.calculateScore(request1, requestedDate, Duration.ofHours(1));
        double score2 = generator.calculateScore(request2, requestedDate, Duration.ofHours(1));

        assertTrue(score2 < score1);
    }

    @Test
    void should_decrease_for_date_far_for_requestDate() {
        ProposalRequest request1 = new ProposalRequest(requestedDate, Duration.ofHours(1), 10, room1.capacity());
        ProposalRequest request2 = new ProposalRequest(requestedDate, Duration.ofMinutes(30), 10, room1.capacity());

        double score1 = generator.calculateScore(request1, requestedDate, Duration.ofHours(1));
        double score2 = generator.calculateScore(request2, requestedDate.plusDays(10), Duration.ofHours(1));

        assertTrue(score2 < score1);
    }

}