package org.helmo.mma.admin.presentations;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.Event;
import org.helmo.mma.admin.domains.Slot;
import org.helmo.mma.admin.domains.services.ICalendarRepository;
import org.helmo.mma.admin.domains.services.IWoringDaySlot;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.util.*;
import java.util.regex.Pattern;

/**
 * This manages data presentation
 */
public class Presenter {
    private IWoringDaySlot woringDaySlot;
    private ICalendarRepository calendar;
    private StringBuilder grid;
    private static final Logger LOGGER = LogManager.getLogger();
    /**
     * Constructor
     * @param slots : the slots for today
     */
    public Presenter(IWoringDaySlot slots, ICalendarRepository calendar){
        this.woringDaySlot = slots;
        this.calendar = calendar;
    }

    public List<Slot> findAvailableRoomsForMeeting(int duration, int numberOfPeople){
        return null;
    }

    /**
     * This method formats the grid before displaying it in the view.
     * @return : a StringBulder containing the contents of the grid
     */
    public void prepareGrid() {
        grid = new StringBuilder();
        String columnSeparator = "|";
        String lineSeparator = "\n";
        List<List<String>> receivedGrid = woringDaySlot.buildSlotsGrid();
        // Déterminer la longueur maximale de chaque colonne
        int[] maxColumnWidths = new int[receivedGrid.get(0).size()];
        computColumnMaxLength(receivedGrid, maxColumnWidths);
        String rowDivider = computeRowLength(maxColumnWidths, columnSeparator, receivedGrid);
        // Ajouter la ligne de séparation avant le tableau
        grid.append(rowDivider).append(lineSeparator);
        formattedGrid(receivedGrid, grid, maxColumnWidths, columnSeparator, lineSeparator, rowDivider);
        // Ajouter la ligne de séparation après le tableau
        grid.append(rowDivider).append(lineSeparator);
    }

    private void formattedGrid(List<List<String>> receivedGrid, StringBuilder formattedGrid, int[] maxColumnWidths, String columnSeparator, String lineSeparator, String rowDivider) {
        // Construire la grille formatée
        for (List<String> row : receivedGrid) {
            formattedGrid.append("|");
            for (int i = 0; i < row.size(); i++) {
                String cell = row.get(i);

                // Ajouter des espaces là ou il y a des heures avec minutes non nulles
                if (cell.matches("\\d{1,2}h\\d{2}")) {
                    cell = "  ";
                }

                // Ajouter la cellule avec padding à droite pour atteindre la largeur maximale de la colonne
                formattedGrid.append(padRight(cell, maxColumnWidths[i]));

                // Ajouter le séparateur de colonnes, sauf après la dernière colonne
                if (i < row.size() - 1) {
                    formattedGrid.append(columnSeparator);
                }
            }
            formattedGrid.append("|").append(lineSeparator);

            // Ajouter la ligne de séparation sauf après la dernière ligne
            if (receivedGrid.indexOf(row) != receivedGrid.size() - 1) {
                formattedGrid.append(rowDivider).append(lineSeparator);
            }
        }
    }

    private String computeRowLength(int[] maxColumnWidths, String columnSeparator, List<List<String>> receivedGrid) {
        // Calculer la longueur totale de la ligne de séparation
        int totalWidth = Arrays.stream(maxColumnWidths).sum() + (columnSeparator.length() * (receivedGrid.get(0).size() - 1)) + 2;
        String rowDivider = "_".repeat(totalWidth);
        return rowDivider;
    }

    private String padRight(String text, int length) {
        // Ajouter des espaces à droite pour atteindre la longueur spécifiée
        return String.format("%-" + length + "s", text);
    }

    private void computColumnMaxLength(List<List<String>> grid, int[] maxColumnWidths) {
        // Calculer la largeur maximale de chaque colonne
        for (List<String> row : grid) {
            for (int i = 0; i < row.size(); i++) {
                maxColumnWidths[i] = Math.max(maxColumnWidths[i], row.get(i).length());
            }
        }
    }
    //TODO méthode à déplacer vers le repo
    public void dateAvailabilities(LocalDate date) throws IOException {
        woringDaySlot.buildRoomsAvailabilities(woringDaySlot.buildSlotsGrid(), date, calendar.loadEventsForToday(date));
        prepareGrid();
    }

    /**
     * This method manages all the user's request
     * @param choix : the user's choise
     */
    public void requestManager(int choix){
        if(choix == 1){
            setDate();
        }else {
            System.out.println("Fin du programme!");
        }
    }

    public void setDate() {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            System.out.println("Encoder la date pour laquelle vous voulez connaitre les disponibilites (YYYY-MM-DD) : ");
            String date = reader.readLine();
            while (!isValidDate(date)) {
                System.out.println("Encoder une date valide! (YYYY-MM-DD) : ");
                date = reader.readLine();
            }
            dateAvailabilities(formatedDate(date));
        }catch (IOException e) {
            LOGGER.error("Erreur : Vous devez saisir un entier.");
            e.printStackTrace();
        }
    }

    private LocalDate formatedDate(String date){
        String [] valeurs = date.split("-");
        int year = Integer.parseInt(valeurs[0].trim());
        int month = Integer.parseInt(valeurs[1].trim());
        int day = Integer.parseInt(valeurs[2].trim());
        return LocalDate.of(year, month, day);
    }

    private boolean isValidDate(String date) {
        String regEx = "^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])$";
        Pattern pattern = Pattern.compile(regEx);
        return pattern.matcher(date).matches();
    }

    public LocalDate getDate(){
        return woringDaySlot.getDate();
    }
    public StringBuilder getWorkingGrid() {
        return grid;
    }
}
