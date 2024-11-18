package org.helmo.mma.admin.presentations;

import java.time.LocalDate;
import java.util.Scanner;

public interface IView {
    void displayGrid(StringBuilder grid, String date);
    int menu(Scanner sc);
    //void encodeReservation();
    void displayEvent(StringBuilder event);
    void displayProposals(StringBuilder proposals);
}
