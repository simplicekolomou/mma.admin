package org.helmo.mma.admin.presentations;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.*;
import org.helmo.mma.admin.domains.entities.Event;
import org.helmo.mma.admin.domains.exceptions.NotFoundRoomException;
import org.helmo.mma.admin.domains.exceptions.NotFoundUserException;
import org.helmo.mma.admin.domains.exceptions.OccupiedException;
import org.helmo.mma.admin.domains.exceptions.OutOfCapacityException;
import org.helmo.mma.admin.domains.services.IEventDTO;
import org.helmo.mma.admin.domains.services.ICalendar;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * This manages data presentation
 */
public class Presenter {
    private final IView view;
    private String date;
    private final PresenterFormatter formatter;
    private final ICalendar calendar;
    private final ReservationRequest request;
    private final IEventDTO eventMapper;
    private static final Logger LOGGER = LogManager.getLogger();
    private final ProposalGenerator proposalGenerator;

    /**
     * Constructor
     *
     * @param formatter         : the grid formatter
     * @param view              : the view
     * @param calendar          : calendar
     * @param request           : the reservation request
     * @param eventMapper       : the event mapper
     * @param proposalGenerator : the proposal generator
     */
    public Presenter(PresenterFormatter formatter, IView view, ICalendar calendar, ReservationRequest request, IEventDTO eventMapper, ProposalGenerator proposalGenerator){
        this.formatter = formatter;
        this.view = view;
        this.calendar = calendar;
        this.request = request;
        this.eventMapper = eventMapper;
        this.proposalGenerator = proposalGenerator;
        this.date = LocalDate.now().toString();
    }
    /**
     * This method manages all the user's request
     * @param choix : the user's choise
     */
    public void requestManager(int choix){
        switch (choix){
            case 1: {
                String date = encodeDate();
                StringBuilder grid = formatter.formatGrid(date);
                view.displayGrid(grid, date);
            }
            break;
            case 2: {
                encodeReservation();
            }
            break;
            case 3:
                Event event = findReservation();
                if(event != null){
                    ReservationDatas reservationDatas = eventMapper.eventToEventDTO(event);
                    StringBuilder formattedEvent = formatter.formatEvent(reservationDatas);
                    view.displayEvent(formattedEvent);
                }else {
                    System.out.println("Aucune correspondance trouvée!");
                }
            break;
            case 4:
                List<Proposal> proposals = generetedProposal();
                view.displayProposals(formatter.formatedProposals(proposals));
                break;
            case 5:
                System.out.println("Fin du programme!");
                break;
            default:
                System.out.println("Votre choix n'est pas valide!");
        }
    }

    /**
     * This method is used to encode a reservation.
     */
    public void encodeReservation() {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            String idRoom = consoleInput(reader, "Encoder l'identifiant de la salle : ");
            String matricule = consoleInput(reader, "Encoder votre matricule : ");
            String summary = consoleInput(reader, "Encoder le titre de la reservation : ");
            String date = consoleValidDate(reader);
            LocalTime startTime = consoleValidTime(reader, "Encoder l'heure de debut (HH:MM) : ");
            LocalTime endTime = consoleValidTime(reader, "Encoder l'heure de fin (HH:MM) : ");
            String description = consoleInput(reader, "Encoder la description de la reservation : ");
            int nbrePerson = Integer.parseInt(consoleInput(reader, "Encoder le nombre de personne : "));

            Reservation reservation = new Reservation(idRoom, matricule, LocalDate.parse(date),
                    new Slot(startTime, endTime), description, summary, nbrePerson);

            processReservation(reservation, date);
        } catch (IOException e) {
            LOGGER.error("Erreur de saisie : " + e.getMessage());
        }
    }

    private String consoleInput(BufferedReader reader, String promptMessage) throws IOException {
        System.out.println(promptMessage);
        return reader.readLine();
    }

    private String consoleValidDate(BufferedReader reader) throws IOException {
        String date = consoleInput(reader, "Encoder la date de la reservation (YYYY-MM-DD) : ");
        while (!isValidDate(date)) {
            date = consoleInput(reader, "Encoder une date valide! (YYYY-MM-DD) : ");
        }
        setDate(date);
        return date;
    }

    private LocalTime consoleValidTime(BufferedReader reader, String promptMessage) throws IOException {
        String timeInput = consoleInput(reader, promptMessage);
        while (!isValidTime(timeInput)) {
            timeInput = consoleInput(reader, "Encoder une heure valide! (HH:MM) : ");
        }
        return LocalTime.parse(timeInput);
    }

    private void processReservation(Reservation reservation, String date) {
        try {
            if (request.isValidReservation(reservation)) {
                request.addReservation(reservation);
                formatter.formatGrid(date);
                view.displayGrid(formatter.formatGrid(date), reservation.date().toString());
            } else {
                LOGGER.error("La reservation est invalide!");
            }
        } catch (NotFoundUserException | NotFoundRoomException | OutOfCapacityException | OccupiedException e) {
            LOGGER.error(e.getMessage());
            System.out.println(e.getMessage());
        }
    }

    private boolean isValidTime(String time){
        String regEx = "^(0[0-9]|1[0-9]|2[0-3]):[0-5][0-9]$";
        Pattern pattern = Pattern.compile(regEx);
        return pattern.matcher(time).matches();
    }

    /**
     * This method is used to encode a date.
     * @return : returns the date entered as a string.
     */
    public String encodeDate() {
        String date = null;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            System.out.println("Encoder la date pour laquelle vous voulez connaitre les disponibilites (YYYY-MM-DD) : ");
            date = reader.readLine();
            while (!isValidDate(date)) {
                System.out.println("Encoder une date valide! (YYYY-MM-DD) : ");
                date = reader.readLine();
            }
        }catch (IOException e) {
            LOGGER.error("Erreur : Vous devez saisir un entier." + e.getMessage());

        }
        return date;
    }

    private boolean isValidDate(String date) {
        String regEx = "^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])$";
        Pattern pattern = Pattern.compile(regEx);
        return pattern.matcher(date).matches();
    }

    /**
     * This method asks the view to display the application's menubar.
     */
    public void menu(){
        int choix = view.menu();
        while (choix < 1 || choix > 5) {
            System.out.println("Veuillez choisir entre 1 et 2.");
            choix = view.menu();
        }
        requestManager(choix);
    }

    /**
     * This method asks the view to display today's calendar.
     */
    public void display(){
        view.displayGrid(formatter.formatGrid(date), date);
    }


    /**
     * This method sets the calendar date
     * @param date : the date for which to display the calendar
     */
    public void setDate(String date){
        this.date = date;
    }

    /**
     * This method is used to search for a reservation.
     * @return : it returns the reservation if found, displays: no match found otherwise.
     */
    public Event findReservation() {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            LocalDate date = LocalDate.parse(consoleValidDate(reader));
            LocalTime startTime = consoleValidTime(reader, "Encoder l'heure de début (HH:MM) : ");
            LocalTime endTime = consoleValidTime(reader, "Encoder l'heure de fin (HH:MM) : ");
            Slot slot = new Slot(startTime, endTime);

            String idRoom = consoleInput(reader, "Encoder l'id de la salle : ");
            return calendar.searchReservation(formatter.formatedDate(date.toString()), idRoom, slot);
        } catch (IOException e) {
            LOGGER.error("Erreur de saisie : ", e);
        }
        return null;
    }
    
    /**
     * This method allows the user to enter a date, a room and a number
     * of people in order to receive booking proposals.
     * @return : Return the 5 best proposals.
     */
    public List<Proposal> generetedProposal() {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            LocalDate date = LocalDate.parse(consoleValidDate(reader));
            int nbPerson = promptInt(reader, "Encoder le nombre de personne : ");
            Duration duration = promptDuration(reader, "Encoder la durée (en heures) : ");

            return proposalGenerator.generateProposals(nbPerson, date, duration);

        } catch (IOException e) {
            LOGGER.error("Erreur de saisie : Vous devez saisir un entier.", e);
        }
        return new ArrayList<>();
    }
    private int promptInt(BufferedReader reader, String message) throws IOException {
        System.out.println(message);
        return Integer.parseInt(reader.readLine());
    }

    private Duration promptDuration(BufferedReader reader, String message) throws IOException {
        int hours = promptInt(reader, message);
        return Duration.ofHours(hours);
    }
}
