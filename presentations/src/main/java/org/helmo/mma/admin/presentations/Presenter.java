package org.helmo.mma.admin.presentations;

import org.helmo.mma.admin.domains.Slot;
import org.helmo.mma.admin.domains.services.IPresenter;
import org.helmo.mma.admin.domains.services.IWoringDaySlot;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.LongAccumulator;

/**
 * This manages data presentation
 */
public class Presenter {
    private IWoringDaySlot woringDaySlot;
    private StringBuilder grid;
    /**
     * Constructor
     * @param slots : the slots for today
     */
    public Presenter(IWoringDaySlot slots){
        this.woringDaySlot = slots;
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

                // Ajouter la cellule avec padding (espaces à droite) pour atteindre la largeur maximale de la colonne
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
        return String.format("%-" + length + "s", text); // Ajouter des espaces à droite pour atteindre la longueur spécifiée
    }

    private void computColumnMaxLength(List<List<String>> grid, int[] maxColumnWidths) {
        // Calculer la largeur maximale de chaque colonne
        for (List<String> row : grid) {
            for (int i = 0; i < row.size(); i++) {
                maxColumnWidths[i] = Math.max(maxColumnWidths[i], row.get(i).length());
            }
        }
    }
    public void dateAvailabilities(LocalDate date){
        System.out.println("Je suis appélé");
    }

    public void requestManager(){

    }

    public LocalDate getDate(){
        return woringDaySlot.getDate();
    }
    public StringBuilder getWorkingGrid() {

        return grid;
    }
}
