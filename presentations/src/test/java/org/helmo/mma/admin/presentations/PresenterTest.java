package org.helmo.mma.admin.presentations;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.*;
import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.domains.exceptions.NotFoundRoomException;
import org.helmo.mma.admin.domains.exceptions.NotFoundUserException;
import org.helmo.mma.admin.domains.exceptions.OccupiedException;
import org.helmo.mma.admin.domains.exceptions.OutOfCapacityException;
import org.helmo.mma.admin.domains.ports.IReservationDto;
import org.helmo.mma.admin.domains.ports.IMyCalendar;
import org.helmo.mma.admin.domains.ports.ServiceDao;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.io.*;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PresenterTest {
    private static final Logger LOGGER = LogManager.getLogger();
    @Mock
    private PresenterFormatter formatter;
    @Mock
    private ProposalGenerator proposals;
    @Mock
    private IView view;
    private Presenter presenter;
    private final InputStream originalSystemIn = System.in;
    private final PrintStream originalOut = System.out;
    @Mock
    private IPresenterServices services;
    @Mock
    private IMyCalendar calendar;
    @Mock
    private IReservationDto eventMapper;
    private ReservationValidator request;
    @Mock
    private ServiceDao serviceDao;
    private Reservation reservation;

    @BeforeEach
    void setUp() {
        services = mock(PresenterServices.class);
        formatter = mock(PresenterFormatter.class);
        view = mock(IView.class);
        presenter = new Presenter(formatter, view, services);
        proposals = mock(ProposalGenerator.class);
        calendar = mock(IMyCalendar.class);
        eventMapper = mock(IReservationDto.class);
        request = mock(ReservationValidator.class);
        serviceDao = mock(ServiceDao.class);
        reservation = new Reservation("R001", "A12345", LocalDate.now(),
                new Slot(LocalTime.of(10, 0), LocalTime.of(11, 0)), "Réunion", 5);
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
    void should_display_grid_when_requestManager_choice_is_1() {
        // Simuler l'entrée utilisateur pour la date
        String simulatedInput = "2024-11-03\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

        // Configurer les mocks pour retourner les valeurs attendues
        StringBuilder builder = new StringBuilder("grid");
        when(formatter.formatGrid("2024-11-03")).thenReturn(builder);
        when(view.encodeDate(any())).thenReturn(LocalDate.of(2024, 11, 03));

        // Initialiser le Scanner avec les entrées simulées
        Scanner scanner = new Scanner(System.in);
        when(view.menu(scanner)).thenReturn(1);

        // Appeler la méthode requestManager avec le choix 1
        presenter.requestManager(scanner, 1);

        // Vérifier que les méthodes attendues ont été appelées avec les bons arguments
        verify(formatter).formatGrid("2024-11-03");
        verify(view).displayGrid(builder, "2024-11-03");
    }

    @Test
    public void should_find_reservation_when_option_is_3() throws IOException {
        // Simuler les entrées utilisateur
        String simulatedInput = "2024-11-03\n10:00\nR001\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));
        Scanner scanner = new Scanner(System.in);

        // Configurer les mocks pour retourner les valeurs attendues
        Reservation reservation = new Reservation("R001", "A12345", LocalDate.of(2024, 11, 03), new Slot(LocalTime.of(10, 0), LocalTime.of(11, 0)), "Réunion", 5);
        List<ServiceDatas> serviceDatas = Collections.emptyList();
        ReservationAndServiceDatas reservationAndServiceDatas = new ReservationAndServiceDatas(reservation, serviceDatas);
        when(view.encodeDate(scanner)).thenReturn(LocalDate.of(2024, 11, 03));
        when(services.calendar()).thenReturn(calendar);
        when(services.reservationMapper()).thenReturn(eventMapper);
        when(presenter.findReservation(scanner)).thenReturn(reservationAndServiceDatas);

        // Appeler la méthode requestManager avec le choix 3
        presenter.requestManager(scanner, 3);
        ReservationAndServiceDatas result = presenter.findReservation(scanner);

        // Vérification
        assertEquals(reservationAndServiceDatas, result);
        verify(view).displayEvent(any());
    }
    @Test
    public void should_encode_reservationd_when_option_is_2() throws OccupiedException, OutOfCapacityException, NotFoundUserException, NotFoundRoomException, IOException {
        // Simuler les entrées utilisateur pour toutes les invites de encodeReservation()
        String simulatedInput = """
        R001
        A12345
        10:00
        11:00
        Réunion
        5
        1
        """;

        // Rediriger System.in avec les données simulées
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));
        Scanner scanner = new Scanner(System.in);

        // Configurer les mocks pour le processus de réservation
        when(view.consoleInput(scanner, "Encoder l'identifiant de la salle : ")).thenReturn("R001");
        when(view.consoleInput(scanner, "Encoder votre matricule : ")).thenReturn("A12345");
        when(view.consoleValidTime(scanner, "Encoder l'heure de debut (HH:MM) : ")).thenReturn(LocalTime.of(10, 0));
        when(view.consoleValidTime(scanner, "Encoder l'heure de fin (HH:MM) : ")).thenReturn(LocalTime.of(11, 0));
        when(view.consoleInput(scanner, "Encoder la description de la reservation : ")).thenReturn("Réunion");
        when(view.consoleValidInt(scanner, "Encoder le nombre de personnes : ")).thenReturn(5);
        when(view.selectServices(scanner)).thenReturn(Collections.emptySet());
        when(services.proposalServices()).thenReturn(serviceDao);
        when(serviceDao.getAllServices()).thenReturn(Collections.emptyList());
        when(services.request()).thenReturn(request);
        when(services.request().isValidReservation(reservation)).thenReturn(true);

        // Appeler encodeReservation
        presenter.requestManager(scanner, 2);

        // Vérifier que processReservation a bien fait les appels attendus
        verify(services.request()).isValidReservation(reservation);
        verify(services.request()).addReservation(reservation, Collections.emptySet());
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
        Reservation reservation = new Reservation("R001", "A12345", LocalDate.now(), new Slot(LocalTime.of(10, 0), LocalTime.of(11, 0)), "Réunion", 5);
        ReservationAndServiceDatas reservationAndServiceDatas = new ReservationAndServiceDatas(reservation, Collections.emptyList());
        when(view.encodeDate(scanner)).thenReturn(LocalDate.of(2024, 11, 03));
        when(services.calendar()).thenReturn(calendar);
        when(services.calendar().searchReservation(any(), any(), any())).thenReturn(reservationAndServiceDatas);
        when(services.reservationMapper()).thenReturn(eventMapper);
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
        when(view.encodeDate(scanner)).thenReturn(LocalDate.of(2024, 11, 03));
        when(services.calendar()).thenReturn(calendar);
        when(services.reservationMapper()).thenReturn(eventMapper);
        ReservationAndServiceDatas result = presenter.findReservation(scanner);

        assertNull(result);
    }

    @Test
    void should_return_empty_list_when_generateProposal_throws_exception() {
        // Simulate invalid date input to trigger exception
        String simulatedInput = "2024-11-19\n5\n20\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));
        Scanner scanner = new Scanner(System.in);
        when(services.proposalGenerator()).thenReturn(proposals);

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
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
        Scanner scanner = new Scanner(System.in);
        presenter.menu();

        verify(view).menu(any());
    }

    @Test
    public void should_return_proposals_when_the_option_is_4() {
        // Définir les valeurs de simulation
        String simulatedInput = "2024-11-03\n5\n2\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

        when(services.proposalGenerator()).thenReturn(proposals);
        Scanner scanner = new Scanner(System.in);

        presenter.requestManager(scanner,4);

        // Vérifier que displayProposals a été appelé avec les propositions formatées
        verify(view).displayProposals(any());
    }

    @Test
    public void should_generate_proposals() throws IOException {
        // Définir les valeurs de simulation
        String simulatedInput = "2024-11-03\n5\n2\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

        // Créer des résultats attendus
        List<Proposal> expectedProposals = List.of(
                new Proposal("R001", LocalDate.of(2024, 11, 3), new Slot(LocalTime.of(10, 0), LocalTime.of(12, 0)), 5)
        );
        Scanner scanner = new Scanner(System.in);
        // Configurer le mock pour renvoyer le résultat attendu
        when(services.proposalGenerator()).thenReturn(proposals);
        when(view.encodeDate(scanner)).thenReturn(LocalDate.of(2024, 11, 3));
        when(view.consoleValidInt(scanner, "Encoder le nombre de personnes : ")).thenReturn(5);
        when(view.promptDuration(scanner)).thenReturn(Duration.ofHours(2));
        when(services.proposalGenerator().generateProposals(5, LocalDate.of(2024, 11, 3), Duration.ofHours(2))).thenReturn(expectedProposals);

        // Exécuter la méthode
        List<Proposal> result = presenter.generetedProposal(scanner);

        // Vérifier que generateProposals a été appelé avec les bons arguments
        verify(proposals).generateProposals(5, LocalDate.of(2024, 11, 3), Duration.ofHours(2));

        // Vérifier que le résultat est comme attendu
        assertEquals(expectedProposals, result);
    }

    @Test
    void should_generate_proposals_when_requestManager_choice_is_4() throws IOException {
        String simulatedInput = "2024-11-03\n5\n2\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));
        Scanner scanner = new Scanner(System.in);
        List<Proposal> expectedProposals = List.of(new Proposal("R001", LocalDate.of(2024, 11, 3), new Slot(LocalTime.of(10, 0), LocalTime.of(12, 0)), 5));
        when(services.proposalGenerator()).thenReturn(proposals);
        when(view.encodeDate(scanner)).thenReturn(LocalDate.of(2024, 11, 3));
        when(view.consoleValidInt(scanner, "Encoder le nombre de personnes : ")).thenReturn(5);
        when(view.promptDuration(scanner)).thenReturn(Duration.ofHours(2));
        when(services.proposalGenerator().generateProposals(5, LocalDate.of(2024, 11, 3), Duration.ofHours(2))).thenReturn(expectedProposals);
        when(formatter.formatedProposals(expectedProposals)).thenReturn(new StringBuilder("formatted proposals"));

        presenter.requestManager(scanner, 4);

        verify(services.proposalGenerator()).generateProposals(5, LocalDate.of(2024, 11, 3), Duration.ofHours(2));
        verify(view).displayProposals(any(StringBuilder.class));
    }

    @Test
    void should_display_grid() {
        // Simuler l'entrée utilisateur pour la date
        String date = "2024-11-03";
        presenter.setDate(date);

        // Configurer les mocks pour retourner les valeurs attendues
        StringBuilder builder = new StringBuilder("grid");
        when(formatter.formatGrid(date)).thenReturn(builder);

        // Appeler la méthode display
        presenter.display();

        // Vérifier que les méthodes attendues ont été appelées avec les bons arguments
        verify(formatter).formatGrid(date);
        verify(view).displayGrid(builder, date);
    }
}