package org.helmo.mma.admin.presentations;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.*;
import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.domains.exceptions.NotFoundRoomException;
import org.helmo.mma.admin.domains.exceptions.NotFoundUserException;
import org.helmo.mma.admin.domains.exceptions.OccupiedException;
import org.helmo.mma.admin.domains.exceptions.OutOfCapacityException;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

/**
 * This manages data presentation
 */
public class Presenter {
        private final IView view;
        private String date;
        private final PresenterFormatter formatter;
        private final IPresenterServices services;
        private static final Logger LOGGER = LogManager.getLogger();

        /**
     * Constructor
     *
     * @param formatter         : the grid formatter
     * @param view              : the view
*    * @param services          : the presenter services
     */
    public Presenter(PresenterFormatter formatter, IView view, IPresenterServices services) {
        this.formatter = formatter;
        this.view = view;
        this.services = services;
        this.date = LocalDate.now().toString();
    }
    /**
     * This method manages all the user's request
     * @param sc : the scanner
     */
    public void requestManager(Scanner sc, int choice){
        switch (choice){
            case 1: requestManagerCase1(sc);
            break;
            case 2: requestManagerCase2(sc);
            break;
            case 3: requestManagerCase3(sc);
            break;
            case 4: requestManagerCase4(sc);
            break;
            case 5: LOGGER.info("Fin du programme!");
            break;
        }
    }

    private void requestManagerCase2(Scanner sc) {
        encodeReservation(sc);
        menu();
    }

    private void requestManagerCase4(Scanner sc) {
        List<Proposal> proposals = generetedProposal(sc);
        view.displayProposals(formatter.formatedProposals(proposals));
        menu();
    }

    private void requestManagerCase1(Scanner sc) {
        String date = view.encodeDate(sc).toString();
        StringBuilder grid = formatter.formatGrid(date);
        view.displayGrid(grid, date);
        menu();
    }

    private void requestManagerCase3(Scanner sc) {
        Reservation event = findReservation(sc);
        if(event != null){
            ReservationDatas reservationDatas = services.eventMapper().ReservationToReservationDto(event);
            StringBuilder formattedEvent = formatter.formatEvent(reservationDatas);
            view.displayEvent(formattedEvent);
        }else {
            LOGGER.info("Aucune correspondance trouvée!");
        }
        menu();
    }

    /**
     * This method is used to encode a reservation.
     */
    public void encodeReservation(Scanner sc) {
        try{
            String idRoom = view.consoleInput(sc, "Encoder l'identifiant de la salle : ");
            String matricule = view.consoleInput(sc, "Encoder votre matricule : ");
            LocalTime startTime = view.consoleValidTime(sc, "Encoder l'heure de debut (HH:MM) : ");
            LocalTime endTime = view.consoleValidTime(sc, "Encoder l'heure de fin (HH:MM) : ");
            String description = view.consoleInput(sc, "Encoder la description de la reservation : ");
            int nbrePerson = view.consoleValidInt(sc, "Encoder le nombre de personnes : ");
            view.displayServices(formatter.formatedService(services.proposalServices().getAllServices()));
            Set<Integer> selectedServices = view.selectServices(sc);
            selectedServices.forEach(service -> System.out.println("Service ID: " + service));
            Reservation reservation = new Reservation(idRoom, matricule, LocalDate.parse(date),
                    new Slot(startTime, endTime), description, nbrePerson);
            processReservation(reservation, date, selectedServices);
        }catch (IOException e){
            LOGGER.error("Erreur de saisie : ", e);
        }
    }

    private void processReservation(Reservation reservation, String date, Set<Integer> selectedServices) {
        try {
            if (services.request().isValidReservation(reservation)) {
                services.request().addReservation(reservation, selectedServices);
                formatter.formatGrid(date);
                view.displayGrid(formatter.formatGrid(date), reservation.date().toString());
            } else {
                LOGGER.error("La reservation est invalide!");
            }
        } catch (NotFoundUserException | NotFoundRoomException | OutOfCapacityException | OccupiedException e) {
            LOGGER.error(e.getMessage());
        }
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
    public Reservation findReservation(Scanner sc) {
        try {
            LocalDate date = view.encodeDate(sc);
            sc.nextLine();
            LocalTime startTime = view.consoleValidTime(sc, "Encoder l'heure de début (HH:MM) : ");

            String idRoom = view.consoleInput(sc, "Encoder l'id de la salle : ");
            return services.calendar().searchReservation(formatter.formatedDate(date.toString()), idRoom, startTime);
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
            LocalDate date = view.encodeDate(sc);
            int nbPerson = view.consoleValidInt(sc, "Encoder le nombre de personnes : ");
            Duration duration = view.promptDuration(sc);

            return services.proposalGenerator().generateProposals(nbPerson, date, duration);

        } catch (IOException e) {
            LOGGER.error("Erreur de saisie : Vous devez saisir un entier.", e);
        }
        return new ArrayList<>();
    }
}
