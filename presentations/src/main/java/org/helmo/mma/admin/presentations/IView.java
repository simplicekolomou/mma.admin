package org.helmo.mma.admin.presentations;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Scanner;
import java.util.Set;

/**
 * This interface is implement by the view class to display data
 */
public interface IView {
    /**
     * This method displays the grid
     * @param grid : the grid to be displayed
     * @param date : the date to be displayed
     */
    void displayGrid(StringBuilder grid, String date);

    /**
     * This method displays the menu
     * @param sc : the scanner
     * @return : returns the user's choice
     */
    int menu(Scanner sc);

    /**
     * This method is used to get the user's input
     * @param sc : the scanner
     * @param promptMessage : the message to be displayed
     * @return : returns the user's input
     */
    String consoleInput(Scanner sc, String promptMessage) throws IOException;

    /**
     * This method is used to get valid int input from the user
     * @param sc : the scanner
     * @param promptMessage : the message to be displayed
     * @return : returns a valid integer
     */
    int consoleValidInt(Scanner sc, String promptMessage) throws IOException;

    /**
     * This method is used to encode a date.
     * @return : returns the date entered as a string.
     */
    LocalDate encodeDate(Scanner sc, String promptMessage);

    /**
     * This method is used to encode an valid a time
     * @param sc : the scanner
     * @param promptMessage : the message to be displayed
     * @return : returns the time entered
     */
    LocalTime consoleValidTime(Scanner sc, String promptMessage) throws IOException;

    /**
     * This method is used to validate a date
     * @param date : the date to be validated
     * @return : returns true if the date is valid
     */
    boolean isValidDate(String date);

    /**
     * This method displays the event
     * @param event : the event to be display
     */
    void displayEvent(StringBuilder event);

    /**
     * This method displays the proposals
     * @param proposals : the proposals to be displayed
     */
    void displayProposals(StringBuilder proposals);

    /**
     * This method is used to encode a duration
     * @param sc : the scanner
     * @return : returns the duration entered
     */
    Duration promptDuration(Scanner sc) throws IOException;

    /**
     * This method is used to encode the services
     * @param sc : the scanner
     * @return : returns the services selected
     */
    Set<Integer> selectServices(Scanner sc);

    /**
     * This method is used to display the services
     * @param services : the services to be displayed
     */
    void displayServices(StringBuilder services);

    /**
     * This method is used to display an error message
     * @param message : the message to be displayed
     */
    void displayError(String message);
}
