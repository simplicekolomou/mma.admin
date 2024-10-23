package org.helmo.mma.admin.presentations;

import org.helmo.mma.admin.domains.AllRooms;
import org.helmo.mma.admin.domains.Slot;
import org.helmo.mma.admin.domains.services.ICalendar;
import java.time.LocalDate;
import java.util.Map;

public class GridFormatter {
    private final ICalendar calendar;
    private final AllRooms rooms;
    private StringBuilder grid;

    public GridFormatter(ICalendar calendar, AllRooms rooms){
        this.calendar = calendar;
        this.rooms = rooms;
        grid = new StringBuilder();
    }

    /**
     * This method formats the grid before displaying it in the view.
     */
    public StringBuilder formatGrid(String date) {
        Map<String, Map<Slot, Boolean>> receivedGrid = calendar.buildCalendar(LocalDate.parse(date), rooms.getRooms());
        int cellWidth = 5;
        String columnSeparator = "|";
        String lineSeparator = "\n";

        // Réinitialiser grid avant de commencer la nouvelle préparation
        grid = new StringBuilder();

        String topBorder = generateRowDivider(cellWidth, calendar.getSlots().size() + 1, columnSeparator);
        grid.append(topBorder).append(lineSeparator);

        // Première ligne : ajout de l'étiquette "Salle" suivie des créneaux horaires
        grid.append(columnSeparator).append(padRight("Salle", cellWidth));
        for (Slot slot : calendar.getSlots()) {
            // Formater l'heure (vide pour les demi-heures)
            String formattedSlot = formatSlot(slot);
            grid.append(columnSeparator).append(padRight(formattedSlot, cellWidth));
        }
        grid.append(columnSeparator).append(lineSeparator);

        // Séparateur horizontal pour l'en-tête
        String rowDivider = generateRowDivider(cellWidth, calendar.getSlots().size() + 1, columnSeparator);
        grid.append(rowDivider).append(lineSeparator);

        // Ajout des lignes pour chaque salle avec les disponibilités
        for (Map.Entry<String, Map<Slot, Boolean>> row : receivedGrid.entrySet()) {
            String roomId = row.getKey();
            // Première colonne avec l'ID de la salle
            grid.append(columnSeparator).append(padRight(roomId, cellWidth));

            for (Slot slot : calendar.getSlots()) {
                boolean isAvailable = row.getValue().get(slot);

                // Afficher "  X  " ou une cellule vide pour les heures pleines et demi-heures
                String displayValue = isAvailable ? "  " : "  X ";

                grid.append(columnSeparator).append(padRight(displayValue, cellWidth));
            }
            grid.append(columnSeparator).append(lineSeparator);

            // Séparateur horizontal entre chaque ligne
            grid.append(rowDivider).append(lineSeparator);
        }
        return grid;
    }

    private String generateRowDivider(int cellWidth, int numColumns, String columnSeparator) {
        // Générer une ligne de séparation basée sur la largeur des cellules et le nombre de colonnes
        String cellDivider = "-".repeat(cellWidth);
        StringBuilder rowDivider = new StringBuilder();
        for (int i = 0; i < numColumns; i++) {
            rowDivider.append(columnSeparator).append(cellDivider);
        }
        // Ajouter le séparateur final
        rowDivider.append(columnSeparator);
        return rowDivider.toString();
    }

    private String padRight(String text, int length) {
        // Ajouter des espaces à droite pour atteindre la longueur spécifiée
        return String.format("%-" + length + "s", text);
    }

    private String formatSlot(Slot slot) {
        String timeString = slot.start().toString().substring(0, 5);
        String hour = timeString.substring(0, 2);
        String minute = timeString.substring(3, 5);
        if (minute.equals("00")) {
            // Si c'est une heure pleine
            return hour + "h";
        } else {
            // Ne rien afficher pour les demi-heures, mais laisser la colonne
            return "";
        }
    }

    /*public StringBuilder formatGrid() {
        Map<String, Map<Slot, Boolean>> receivedGrid = calendar.buildCalendar(date, rooms.getRooms());
        String columnSeparator = "|";
        String rowSeparator = "_";
        String occupiedCell = "X";
        String freeCell = " ";

        // Déterminez le nombre maximum de colonnes (slots)
        int maxColumns = 0;
        for (Map<Slot, Boolean> row : receivedGrid.values()) {
            maxColumns = Math.max(maxColumns, row.size());
        }

        // Construisez l'en-tête (noms des salles)
        grid.append("|");
        for (String roomName : receivedGrid.keySet()) {
            grid.append(roomName).append("|");
        }
        grid.append("\n");
        for (Slot slot : calendar.getSlots()) {
            grid.append(buildLine(receivedGrid, slot, columnSeparator, occupiedCell, freeCell));
        }

        return grid;
    }

    // Méthode pour construire une ligne donnée
    private static String buildLine(Map<String, Map<Slot, Boolean>> receivedGrid, Slot slot, String columnSeparator, String occupiedCell, String freeCell) {
        StringBuilder sb = new StringBuilder();
        sb.append("|");
        for (Map<Slot, Boolean> row : receivedGrid.values()) {
            sb.append(row.getOrDefault(slot, false) ? "X" : " ").append("|");
        }
        sb.append("\n");
        return sb.toString();
    }*/

    public StringBuilder getGrid() {
        return grid;
    }
}
