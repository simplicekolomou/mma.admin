package org.helmo.mma.admin.presentations;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Scanner;
import java.util.Set;

public interface IView {
    void displayGrid(StringBuilder grid, String date);
    int menu(Scanner sc);
    String consoleInput(Scanner sc, String promptMessage) throws IOException;
    int consoleValidInt(Scanner sc, String promptMessage) throws IOException;
    public LocalDate encodeDate(Scanner sc);
    LocalTime consoleValidTime(Scanner sc, String promptMessage) throws IOException;
    boolean isValidDate(String date);
    void displayEvent(StringBuilder event);
    void displayProposals(StringBuilder proposals);
    Duration promptDuration(Scanner sc) throws IOException;
    Set<Integer> selectServices(Scanner sc);
    void displayServices(StringBuilder services);
}
