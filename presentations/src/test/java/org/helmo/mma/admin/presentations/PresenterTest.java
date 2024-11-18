package org.helmo.mma.admin.presentations;

import org.helmo.mma.admin.domains.*;
import org.helmo.mma.admin.domains.entities.Event;
import org.helmo.mma.admin.domains.exceptions.NotFoundRoomException;
import org.helmo.mma.admin.domains.exceptions.NotFoundUserException;
import org.helmo.mma.admin.domains.exceptions.OccupiedException;
import org.helmo.mma.admin.domains.exceptions.OutOfCapacityException;
import org.helmo.mma.admin.domains.services.IMyCalendar;
import org.helmo.mma.admin.domains.services.IEventDTO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.io.*;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PresenterTest {
    @Mock
    private PresenterFormatter formatter;
    @Mock
    private IView view;
    @Mock
    private IMyCalendar calendar;
    @Mock
    private ReservationRequest request;
    @Mock
    private IEventDTO eventMapper;
    @Mock
    private ProposalGenerator proposalGenerator;
    private Presenter presenter;
    private final InputStream originalSystemIn = System.in;
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    @Mock
    private Reservation mockReservation;

    @BeforeEach
    void setUp() {
        formatter = mock(PresenterFormatter.class);
        calendar = mock(IMyCalendar.class);
        request = mock(ReservationRequest.class);
        eventMapper = mock(IEventDTO.class);
        proposalGenerator = mock(ProposalGenerator.class);
        view = mock(IView.class);
        presenter = new Presenter(formatter, view, calendar, request, eventMapper, proposalGenerator);
    }

    @AfterEach
    void tearDown() {
        System.setIn(originalSystemIn);
        System.setOut(originalOut);
    }

    @Test
    void should_construct_presenter() {
        assertNotNull(presenter);
    }

    @Test
    void should_encodeDate_validDate() {
        String simulatedInput = "2024-11-03\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));
        Scanner scanner = new Scanner(System.in);
        String result = presenter.encodeDate(scanner);

        assertEquals("2024-11-03", result);
    }

    @Test
    void should_display_grid_when_requestManager_choice_is_1() {
        String simulatedInput = "2024-11-03\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));
        StringBuilder builder = new StringBuilder("grid");
        when(formatter.formatGrid("2024-11-03")).thenReturn(builder);
        Scanner scanner = new Scanner(System.in);

        presenter.requestManager(scanner, 1);

        verify(formatter).formatGrid("2024-11-03");
        verify(view).displayGrid(builder, "2024-11-03");
    }

    @Test
    public void should_find_reservation_when_option_is_3() {
        // Simuler les entrées utilisateur
        String simulatedInput = """
                2024-11-03
                10:00
                11:00
                R001
                """;

        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));
        Scanner scanner = new Scanner(System.in);
        // Appeler la méthode findReservation
        presenter.requestManager(scanner, 3);

        // Vérifier que le résultat n'est pas null et que searchReservation a été appelé avec les bonnes valeurs
        verify(calendar).searchReservation(formatter.formatedDate("2024-11-03"), "R001", new Slot(LocalTime.of(10, 0), LocalTime.of(11, 0)));
    }
    @Test
    void should_generate_proposals_when_requestManager_choice_is_4() throws IOException {
        String simulatedInput = "2024-11-03\n5\n2\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));
        Scanner scanner = new Scanner(System.in);
        List<Proposal> proposals = List.of(new Proposal("R001", LocalDate.of(2024, 11, 3), new Slot(LocalTime.of(10, 0), LocalTime.of(12, 0)), 5));
        when(proposalGenerator.generateProposals(5, LocalDate.of(2024, 11, 3), Duration.ofHours(2))).thenReturn(proposals);
        when(formatter.formatedProposals(proposals)).thenReturn(new StringBuilder("formatted proposals"));

        presenter.requestManager(scanner, 4);

        verify(proposalGenerator).generateProposals(5, LocalDate.of(2024, 11, 3), Duration.ofHours(2));
        verify(view).displayProposals(any(StringBuilder.class));
    }

    @Test
    public void should_encode_reservationd_when_option_is_2() throws OccupiedException, OutOfCapacityException, NotFoundUserException, NotFoundRoomException {
        // Simuler les entrées utilisateur pour toutes les invites de encodeReservation()
        String simulatedInput = """
        R001
        A12345
        10:00
        11:00
        Réunion
        5
        """;

        // Rediriger System.in avec les données simulées
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));
        Scanner scanner = new Scanner(System.in);
        // Créer un objet Reservation pour les vérifications
        Reservation expectedReservation = new Reservation("R001", "A12345", LocalDate.now(),
                new Slot(LocalTime.of(10, 0), LocalTime.of(11, 0)), "Réunion", 5);

        // Configurer les mocks pour le processus de réservation
        when(request.isValidReservation(expectedReservation)).thenReturn(true);
        //when(request.isRoomAvailable(expectedReservation)).thenReturn(true);

        // Appeler encodeReservation
        presenter.requestManager(scanner, 2);

        // Vérifier que processReservation a bien fait les appels attendus
        verify(request).isValidReservation(expectedReservation);
        verify(request).addReservation(expectedReservation);
    }

    @Test
    public void should_generate_proposals() {
        // Définir les valeurs de simulation
        String simulatedInput = "2024-11-03\n5\n2\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

        // Créer des résultats attendus
        List<Proposal> expectedProposals = List.of(
                new Proposal("R001", LocalDate.of(2024, 11, 3), new Slot(LocalTime.of(10, 0), LocalTime.of(12, 0)), 5)
        );

        // Configurer le mock pour renvoyer le résultat attendu
        when(proposalGenerator.generateProposals(5, LocalDate.of(2024, 11, 3), Duration.ofHours(2)))
                .thenReturn(expectedProposals);
        Scanner scanner = new Scanner(System.in);

        // Exécuter la méthode
        List<Proposal> result = presenter.generetedProposal(scanner);

        // Vérifier que generateProposals a été appelé avec les bons arguments
        verify(proposalGenerator).generateProposals(5, LocalDate.of(2024, 11, 3), Duration.ofHours(2));

        // Vérifier que le résultat est comme attendu
        assertEquals(expectedProposals, result);
    }

    @Test
    void should_call_view_displayEvent_when_event_is_found() throws IOException {
        String simulatedInput = """
                2024-11-03
                10:00
                11:00
                R001
                """;
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));
        Scanner scanner = new Scanner(System.in);
        Event event = new Event("R001", "", "", "A12345", LocalDate.now(), new Slot(LocalTime.of(10, 0), LocalTime.of(11, 0)), "Réunion");
        when(calendar.searchReservation(any(), any(), any())).thenReturn(event);

        presenter.requestManager(scanner, 3);

        verify(view).displayEvent(any());
    }
    @Test
    void should_return_null_when_findReservation_throws_exception() throws IOException {
        String simulatedInput = """
                2024-11-03
                10:00
                11:00
                R001
                """;
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));
        Scanner scanner = new Scanner(System.in);

        Event result = presenter.findReservation(scanner);

        assertNull(result);
    }

    @Test
    void should_return_empty_list_when_generateProposal_throws_exception() throws IOException {
        // Simulate invalid date input to trigger exception
        String simulatedInput = "2024-11-19\n5\n20\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));
        Scanner scanner = new Scanner(System.in);

        // Execute the method
        List<Proposal> result = presenter.generetedProposal(scanner);

        // Verify the result is an empty list
        assertTrue(result.isEmpty());
    }

    @Test
    public void should_call_view_menu_when_the_option_is_invalid() {
        // Cas par défaut : choix invalide
        String simulatedInput = "9\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));
        System.setOut(new PrintStream(outContent));
        Scanner scanner = new Scanner(System.in);
        presenter.menu();

        verify(view).menu(any());
    }

    @Test
    public void should_show_exit_message_when_the_option_is_5() {
        // Cas 5 : Fin du programme
        String simulatedInput = "9\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));
        System.setOut(new PrintStream(outContent));
        Scanner scanner = new Scanner(System.in);
        presenter.requestManager(scanner, 5);

        assertEquals("Fin du programme!", outContent.toString().trim());
    }

    @Test
    public void should_return_proposals_when_the_option_is_4() {
        // Définir les valeurs de simulation
        String simulatedInput = "2024-11-03\n5\n2\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));
        // Cas 4 : Affichage des propositions
        List<Proposal> proposals = new ArrayList<>();
        StringBuilder formattedProposals = new StringBuilder("Propositions formatées");

        when(proposalGenerator.generateProposals(4, LocalDate.now(), Duration.ofHours(2))).thenReturn(proposals);
        when(formatter.formatedProposals(proposals)).thenReturn(formattedProposals);
        Scanner scanner = new Scanner(System.in);

        presenter.requestManager(scanner,4);

        // Vérifier que displayProposals a été appelé avec les propositions formatées
        verify(view).displayProposals(formattedProposals);
    }
}