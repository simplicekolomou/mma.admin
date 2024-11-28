package org.helmo.mma.admin.domains.ports;

import org.helmo.mma.admin.domains.Proposal;
import org.helmo.mma.admin.domains.ReservationAndServiceDatas;

import java.util.List;
import java.util.Scanner;

/**
 * This interface is used to manage the presenter.
 */
public interface IPresenter {

    /**
     * This method manages all the user's request
     * @param sc : the scanner
     */
    void requestManager(Scanner sc, int choice);

    /**
     * This method is used to encode a reservation.
     */
    void encodeReservation(Scanner sc);

    /**
     * This method asks the view to display the application's menubar.
     */
    void menu();

    /**
     * This method asks the view to display today's calendar.
     */
    void display();

    /**
     * This method sets the calendar date
     * @param date : the date for which to display the calendar
     */
    void setDate(String date);

    /**
     * This method is used to search for a reservation.
     * @return : it returns the reservation if found, displays: no match found otherwise.
     */
    ReservationAndServiceDatas findReservation(Scanner sc);

    /**
     * This method allows the user to enter a date, a room and a number
     * of people in order to receive booking proposals.
     * @return : Return the 5 best proposals.
     */
    List<Proposal> generetedProposal(Scanner sc);


}
