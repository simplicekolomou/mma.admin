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
import org.helmo.mma.admin.domains.services.IMyCalendar;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Pattern;

/**
 * This manages data presentation
 */
public class Presenter {
    private final IView view;
    private String date;
    private final PresenterFormatter formatter;
    private final IMyCalendar calendar;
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
    public Presenter(PresenterFormatter formatter, IView view, IMyCalendar calendar, ReservationRequest request, IEventDTO eventMapper, ProposalGenerator proposalGenerator){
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
     * @param sc : the scanner
     */
    public void requestManager(Scanner sc, int choice){
        switch (choice){
            case 1: {
                String date = encodeDate(sc);
                StringBuilder grid = formatter.formatGrid(date);
                view.displayGrid(grid, date);
                menu();
            }
            break;
            case 2: {
                encodeReservation(sc);
                menu();
            }
            break;
            case 3:{
                Event event = findReservation(sc);
                if(event != null){
                    ReservationDatas reservationDatas = eventMapper.eventToEventDTO(event);
                    StringBuilder formattedEvent = formatter.formatEvent(reservationDatas);
                    view.displayEvent(formattedEvent);
                }else {
                    System.out.println("Aucune correspondance trouvée!");
                }
                menu();
            }
            break;
            case 4:{
                List<Proposal> proposals = generetedProposal(sc);
                view.displayProposals(formatter.formatedProposals(proposals));
                menu();
            }
            break;
            case 5:
                System.out.println("Fin du programme!");
                break;
        }
    }

    /**
     * This method is used to encode a reservation.
     */
    public void encodeReservation(Scanner sc) {
        try{
            String idRoom = consoleInput(sc, "Encoder l'identifiant de la salle : ");
            String matricule = consoleInput(sc, "Encoder votre matricule : ");
            LocalTime startTime = consoleValidTime(sc, "Encoder l'heure de debut (HH:MM) : ");
            LocalTime endTime = consoleValidTime(sc, "Encoder l'heure de fin (HH:MM) : ");
            String description = consoleInput(sc, "Encoder la description de la reservation : ");
            int nbrePerson = consoleValidInt(sc, "Encoder le nombre de personnes : ");

            Reservation reservation = new Reservation(idRoom, matricule, LocalDate.parse(date),
                    new Slot(startTime, endTime), description, nbrePerson);

            processReservation(reservation, date);
        }catch (IOException e){
            LOGGER.error("Erreur de saisie : ", e);
        }
    }

    private String consoleInput(Scanner sc, String promptMessage) throws IOException {
        System.out.println(promptMessage);
        return sc.next();
    }

    private String consoleValidDate(Scanner sc) throws IOException {
        String date = consoleInput(sc, "Encoder la date de la reservation (YYYY-MM-DD) : ");
        while (isValidDate(date)) {
            date = consoleInput(sc, "Encoder une date valide! (YYYY-MM-DD) : ");
        }
        setDate(date);
        return date;
    }

    private int consoleValidInt(Scanner sc, String promptMessage) throws IOException {
        int number;
        while (true) {
            System.out.println(promptMessage);
            String input = sc.next();
            if (isValidInt(input)) {
                number = Integer.parseInt(input);
                break;
            } else {
                System.out.println("Encoder un entier valide! : ");
            }
        }
        return number;
    }
    private boolean isValidInt(String input){
        String regEx = "^[0-9]+$";
        Pattern pattern = Pattern.compile(regEx);
        return pattern.matcher(input).matches();
    }

    private LocalTime consoleValidTime(Scanner sc, String promptMessage) throws IOException {
        String timeInput = consoleInput(sc, promptMessage);
        while (!isValidTime(timeInput)) {
            timeInput = consoleInput(sc, "Encoder une heure valide! (HH:MM) : ");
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
    public String encodeDate(Scanner sc) {
        String date;
        System.out.println("Encoder la date (YYYY-MM-DD) : ");
        date = sc.next();
        while (date == null || isValidDate(date)) {
            System.out.println("Encoder une date valide! (YYYY-MM-DD) : ");
            date = sc.next();
        }
        return date;
    }

    private boolean isValidDate(String date) {
        String regEx = "^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])$";
        Pattern pattern = Pattern.compile(regEx);
        return !pattern.matcher(date).matches();
    }

    /**
     * This method asks the view to display the application's menubar.
     */
    public void menu(){
        int choice;
        try (Scanner sc = new Scanner(System.in)) {
            choice = view.menu(sc);
            requestManager(sc, choice);
        }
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
    public Event findReservation(Scanner sc) {
        try {
            LocalDate date = LocalDate.parse(consoleValidDate(sc));
            LocalTime startTime = consoleValidTime(sc, "Encoder l'heure de début (HH:MM) : ");
            LocalTime endTime = consoleValidTime(sc, "Encoder l'heure de fin (HH:MM) : ");
            Slot slot = new Slot(startTime, endTime);

            String idRoom = consoleInput(sc, "Encoder l'id de la salle : ");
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
    public List<Proposal> generetedProposal(Scanner sc) {
        try {
            LocalDate date = LocalDate.parse(consoleValidDate(sc));
            int nbPerson = consoleValidInt(sc, "Encoder le nombre de personnes : ");
            Duration duration = promptDuration(sc);

            return proposalGenerator.generateProposals(nbPerson, date, duration);

        } catch (IOException e) {
            LOGGER.error("Erreur de saisie : Vous devez saisir un entier.", e);
        }
        return new ArrayList<>();
    }
    private int promptInt(Scanner sc, String message) {
        System.out.println(message);
        return Integer.parseInt(sc.nextLine());
    }

    private Duration promptDuration(Scanner sc) throws IOException {
        int hours = consoleValidInt(sc, "Encoder la durée (en heures) : ");
        return Duration.ofHours(hours);
    }
}
