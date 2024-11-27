package org.helmo.mma.admin.views;
import org.helmo.mma.admin.presentations.IView;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.regex.Pattern;

/**
 * This class handles data display
 */
public class View implements IView {
    //private static final Logger LOGGER = LogManager.getLogger();
    @Override
    public void displayGrid(StringBuilder grid, String date) {
        System.out.println("Disponibilités du : "+ date);
        System.out.println(grid.toString());
    }

    /**
     * This method displays the menu
     * @param sc : the scanner
     * @return : returns the user's choice
     */
    @Override
    public int menu(Scanner sc) {
        int choice;
        do {
            displayMenuOptions();
            choice = getUserChoice(sc);
        } while (choice < 1 || choice > 5);
        return choice;
    }

    private void displayMenuOptions() {
        System.out.println("1. Disponibilité pour une autre date");
        System.out.println("2. Encoder une reservation");
        System.out.println("3. Consulter une reservation");
        System.out.println("4. Chercher une disponible");
        System.out.println("5. Quitter");
        System.out.print("Votre choix : ");
    }

    private int getUserChoice(Scanner sc) {
        int choice;
        while (!sc.hasNextInt()) {
            System.out.println("Entrée invalide! Veuillez choisir entre 1 et 5.");
            sc.next(); // Clear the invalid input
            System.out.print("Votre choix : ");
        }
        choice = sc.nextInt();
        sc.nextLine();
        if (choice < 1 || choice > 5) {
            System.out.println("Entrée invalide! Veuillez choisir entre 1 et 5.");
        }
        return choice;
    }

    /**
     * This method displays the event
     * @param event : the event to be display
     */
    @Override
    public void displayEvent(StringBuilder event){
        System.out.println(event);
    }

    /**
     * This method displays the proposals
     * @param proposals : the proposals to be displayed
     */
    @Override
    public void displayProposals(StringBuilder proposals) {
        System.out.println(proposals);
    }

    /**
     * This method is used to get the user's input
     * @param sc : the scanner
     * @param promptMessage : the message to be displayed
     * @return : returns the user's input
     */
    @Override
    public String consoleInput(Scanner sc, String promptMessage) {
        System.out.println(promptMessage);
        return sc.nextLine();
    }

    /**
     * This method is used to get valid int input from the user
     * @param sc : the scanner
     * @param promptMessage : the message to be displayed
     * @return : returns a valid integer
     */
    @Override
    public int consoleValidInt(Scanner sc, String promptMessage) {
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

    /**
     * This method is used to valid an integer
     * @param input : the input to be validated
     * @return : returns true if the input is a valid integer
     */
    private boolean isValidInt(String input){
        String regEx = "^[0-9]+$";
        Pattern pattern = Pattern.compile(regEx);
        return pattern.matcher(input).matches();
    }

    /**
     * This method is used to encode a date.
     * @return : returns the date entered as a string.
     */
    @Override
    public LocalDate encodeDate(Scanner sc) {
        String date;
        System.out.println("Encoder la date (YYYY-MM-DD) : ");
        date = sc.next();
        while (date == null || isValidDate(date)) {
            System.out.println("Encoder une date valide! (YYYY-MM-DD) : ");
            date = sc.next();
        }
        return LocalDate.parse(date);
    }

    /**
     * This method is used to encode an valid a time
     * @param sc : the scanner
     * @param promptMessage : the message to be displayed
     * @return : returns the time entered
     */
    @Override
    public LocalTime consoleValidTime(Scanner sc, String promptMessage) {
        String timeInput = consoleInput(sc, promptMessage);
        while (!isValidTime(timeInput)) {
            timeInput = consoleInput(sc, "Encoder une heure valide! (HH:MM) : ");
        }
        return LocalTime.parse(timeInput);
    }

    private boolean isValidTime(String time){
        String regEx = "^(0[0-9]|1[0-9]|2[0-3]):[0-5][0-9]$";
        Pattern pattern = Pattern.compile(regEx);
        return pattern.matcher(time).matches();
    }

    /**
     * This method is used to validate a date
     * @param date : the date to be validated
     * @return : returns true if the date is valid
     */
    @Override
    public boolean isValidDate(String date) {
        String regEx = "^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])$";
        Pattern pattern = Pattern.compile(regEx);
        return !pattern.matcher(date).matches();
    }

    /**
     * This method is used to encode a duration
     * @param sc : the scanner
     * @return : returns the duration entered
     */
    @Override
    public Duration promptDuration(Scanner sc) throws IOException {
        int hours = consoleValidInt(sc, "Encoder la durée (en heures) : ");
        return Duration.ofHours(hours);
    }

    /**
     * This method is used to encode the services
     * @param sc : the scanner
     * @return : returns the services selected
     */
    @Override
    public Set<Integer> selectServices(Scanner sc) {
        Set<Integer> selectedServices = new HashSet<>();
        System.out.println("Selectionnez les services a ajouter (le numero ou 0 pour 0 service) : ");
        int service = consoleValidInt(sc, "Encoder le numero du service : ");
        while(service != 0) {
            selectedServices.add(service);
            service = consoleValidInt(sc, "Encoder le numero du service suivant : ");
        }
        return selectedServices;
    }

    /**
     * This method is used to display the services
     * @param services : the services to be displayed
     */
    @Override
    public void displayServices(StringBuilder services) {
        System.out.println(services);
    }
}
