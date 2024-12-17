package org.helmo.mma.admin.presentations;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.*;
import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.domains.exceptions.NotFoundRoomException;
import org.helmo.mma.admin.domains.exceptions.NotFoundUserException;
import org.helmo.mma.admin.domains.exceptions.OccupiedException;
import org.helmo.mma.admin.domains.exceptions.OutOfCapacityException;
import org.helmo.mma.admin.domains.ports.IPresenter;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

/**
 * This manages data presentation
 */
public class Presenter implements IPresenter {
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

    @Override
    public void requestManager(Scanner sc, int choice){
        switch (choice){
            case 1 -> requestManagerCase1(sc);
            case 2 -> requestManagerCase2(sc);
            case 3 -> requestManagerCase3(sc);
            case 4 -> requestManagerCase4(sc);
            case 5 -> LOGGER.info("Fin du programme!");
            default -> {}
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
        String date = view.encodeDate(sc, "Encoder la date (YYYY-MM-DD) : ").toString();
        StringBuilder grid = formatter.formatGrid(date);
        view.displayGrid(grid, date);
        menu();
    }

    private void requestManagerCase3(Scanner sc) {
        ReservationAndServiceDatas reservation = findReservation(sc);
        if(reservation != null){
            ReservationDatas reservationDatas = services.reservationMapper().reservationToReservationDto(reservation);
            StringBuilder formattedReservation = formatter.formatReservation(reservationDatas);
            view.displayEvent(formattedReservation);
        }else {
            logandDisplayError("Aucune correspondance trouvée!");
        }
        menu();
    }

    @Override
    public void encodeReservation(Scanner sc) {
        try{
            String idRoom = view.consoleInput(sc, "Encoder l'identifiant de la salle : ");
            String matricule = view.consoleInput(sc, "Encoder votre matricule : ");
            String reservationDate = view.encodeDate(sc, "Encoder la date (YYYY-MM-DD) : ").toString();
            LocalTime startTime = view.consoleValidTime(sc, "Encoder l'heure de debut (HH:MM) : ");
            LocalTime endTime = view.consoleValidTime(sc, "Encoder l'heure de fin (HH:MM) : ");
            String description = view.consoleInput(sc, "Encoder la description de la reservation : ");
            int nbrePerson = view.consoleValidInt(sc, "Encoder le nombre de personnes : ");
            view.displayServices(formatter.formatedService(services.proposalServices().getAllServices()));
            Set<Integer> selectedServices = view.selectServices(sc);
            Reservation reservation = new Reservation(idRoom, matricule, LocalDate.parse(reservationDate), new Slot(startTime, endTime), description, nbrePerson);
            processReservation(reservation, reservationDate, selectedServices);
        }catch (IOException e){
            logandDisplayError("Erreur de saisie : ");
        }
    }

    private void logandDisplayError(String message){
        LOGGER.error(message);
        view.displayError(message);
    }

    private void processReservation(Reservation reservation, String date, Set<Integer> selectedServices) {
        try {
            if (services.request().isValidReservation(reservation)) {
                services.request().addReservation(reservation, selectedServices);
                formatter.formatGrid(date);
                view.displayGrid(formatter.formatGrid(date), reservation.date().toString());
            } else {
                logandDisplayError("La reservation est invalide!");
            }
        } catch (NotFoundUserException | NotFoundRoomException | OutOfCapacityException | OccupiedException e) {
            logandDisplayError(e.getMessage());
        }
    }

    @Override
    public void menu(){
        int choice;
        try (Scanner sc = new Scanner(System.in)) {
            choice = view.menu(sc);
            requestManager(sc, choice);
        }
    }

    @Override
    public void display(){
        view.displayGrid(formatter.formatGrid(date), date);
    }


    @Override
    public void setDate(String date){
        this.date = date;
    }

    @Override
    public ReservationAndServiceDatas findReservation(Scanner sc) {
        try {
            LocalDate date = view.encodeDate(sc, "Encoder la date (YYYY-MM-DD) : ");
            LocalTime startTime = view.consoleValidTime(sc, "Encoder l'heure de début (HH:MM) : ");
            String idRoom = view.consoleInput(sc, "Encoder l'id de la salle : ");
            return services.calendar().searchReservation(formatter.formatedDate(date.toString()), idRoom, startTime);
        } catch (IOException e) {
            logandDisplayError("Erreur de saisie : ");
        }
        return null;
    }
    
    @Override
    public List<Proposal> generetedProposal(Scanner sc) {
        try {
            LocalDate date = view.encodeDate(sc, "Encoder la date (YYYY-MM-DD) : ");
            int nbPerson = view.consoleValidInt(sc, "Encoder le nombre de personnes : ");
            Duration duration = view.promptDuration(sc);

            return services.proposalGenerator().generateProposals(nbPerson, date, duration);

        } catch (IOException e) {
            logandDisplayError("Erreur de saisie : Vous devez saisir un entier." + e);
        }
        return new ArrayList<>();
    }
}
