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
                formatter.formatGrid(date);
                StringBuilder grid = formatter.getGrid();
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
        }
    }

    public void encodeReservation(){
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            System.out.println("Encoder l'identifiant de la salle : ");
            String idRoom = reader.readLine();
            System.out.println("Encoder votre matricule : ");
            String matricule = reader.readLine();
            System.out.println("Encoder le titre de la reservation : ");
            String summary = reader.readLine();
            System.out.println("Encoder la date de la reservation (YYYY-MM-DD) : ");
            String newDate = reader.readLine();
            while (!isValidDate(newDate)) {
                System.out.println("Encoder une date valide! (YYYY-MM-DD) : ");
                newDate = reader.readLine();
            }
            setDate(newDate);
            System.out.println("Encoder l'heure de debut (HH:MM) : ");
            String start = reader.readLine();
            while (isValidTime(start)){
                System.out.println("Encoder une heure valide! (HH:MM) : ");
                start = reader.readLine();
            }
            LocalTime startTime = LocalTime.parse(start);
            System.out.println("Encoder l'heure de fin (HH:MM) : ");
            String end = reader.readLine();
            while (isValidTime(end)){
                System.out.println("Encoder une heure valide! (HH:MM) : ");
                end = reader.readLine();
            }
            LocalTime endTime = LocalTime.parse(end);
            blabla result = new blabla(startTime, endTime);
            System.out.println("Encoder la description de la reservation : ");
            String description = reader.readLine();
            System.out.println("Encoder le nombre de personne : ");
            String nbrePerson = reader.readLine();
            Reservation reservation = new Reservation(idRoom, matricule, LocalDate.parse(date), new Slot(result.startTime(), result.endTime()), description, summary, Integer.parseInt(nbrePerson));
            try{
                if(request.isValidReservation(reservation)){
                    request.addReservation(reservation);
                    formatter.formatGrid(date);
                    view.displayGrid(formatter.getGrid(), reservation.date().toString());
                }else {
                    LOGGER.error("La reservation est invalide!");
                }
            }catch (NotFoundUserException | NotFoundRoomException | OutOfCapacityException | OccupiedException e) {
                LOGGER.error(e.getMessage());
                System.out.println(e.getMessage());
            }
        }catch (IOException e) {
            LOGGER.error("Erreur : Vous devez saisir un entier.", e.getMessage());

        }
    }

    private record blabla(LocalTime startTime, LocalTime endTime) {
    }

    private boolean isValidTime(String time){
        String regEx = "^(0[0-9]|1[0-9]|2[0-3]):[0-5][0-9]$";
        Pattern pattern = Pattern.compile(regEx);
        return !pattern.matcher(time).matches();
    }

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
            LOGGER.error("Erreur : Vous devez saisir un entier.", e.getMessage());

        }
        return date;
    }

    private boolean isValidDate(String date) {
        String regEx = "^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])$";
        Pattern pattern = Pattern.compile(regEx);
        return pattern.matcher(date).matches();
    }

    public void menu(){
        int choix = view.menu();
        while (choix < 1 || choix > 5) {
            System.out.println("Veuillez choisir entre 1 et 2.");
            choix = view.menu();
        }
        requestManager(choix);
    }

    public void display(){
        view.displayGrid(formatter.formatGrid(date), date);
    }
    public void setDate(String date){
        this.date = date;
    }
    public Event findReservation(){
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            System.out.println("Encoder la date de la reservation à consulter (YYYY-MM-DD) : ");
            String newDate = reader.readLine();
            while (!isValidDate(newDate)) {
                System.out.println("Encoder une date valide! (YYYY-MM-DD) : ");
                newDate = reader.readLine();
            }
            setDate(newDate);
            System.out.println("Encoder l'heure de debut (HH:MM) : ");
            String start = reader.readLine();
            while (isValidTime(start)){
                System.out.println("Encoder une heure valide! (HH:MM) : ");
                start = reader.readLine();
            }
            LocalTime startTime = LocalTime.parse(start);
            System.out.println("Encoder l'heure de fin (HH:MM) : ");
            String end = reader.readLine();
            while (isValidTime(end)){
                System.out.println("Encoder une heure valide! (HH:MM) : ");
                end = reader.readLine();
            }
            LocalTime endTime = LocalTime.parse(end);
            Slot slot = new Slot(startTime, endTime);
            System.out.println("Encoder l'id de la salle : ");
            String idRoom = reader.readLine();
            return calendar.checkReservation(formatter.formatedDate(date), idRoom, slot);
        }catch (IOException e) {
            LOGGER.error("Erreur : Vous devez saisir un entier.", e.getMessage());

        }
        return null;
    }

    public List<Proposal> generetedProposal(){
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            System.out.println("Encoder la date de la reservation à consulter (YYYY-MM-DD) : ");
            String newDate = reader.readLine();
            while (!isValidDate(newDate)) {
                System.out.println("Encoder une date valide! (YYYY-MM-DD) : ");
                newDate = reader.readLine();
            }
            System.out.println("Encoder le nombre de personne : ");
            int nbPerson = Integer.parseInt(reader.readLine());
            System.out.println("Encoder la durée : ");
            Duration duration = Duration.ofHours(Integer.parseInt(reader.readLine()));
            return proposalGenerator.generateProposals(nbPerson, LocalDate.parse(newDate), duration);

        }catch (IOException e) {
            LOGGER.error("Erreur : Vous devez saisir un entier.", e.getMessage());

        }
        return null;
    }

    public IView getView(){
        return view;
    }
}
