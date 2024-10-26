package org.helmo.mma.admin.presentations;

import org.helmo.mma.admin.domains.AllRooms;
import org.helmo.mma.admin.domains.Proposal;
import org.helmo.mma.admin.domains.ReservationDatas;
import org.helmo.mma.admin.domains.Slot;
import org.helmo.mma.admin.domains.services.ICalendar;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import static java.util.Collections.sort;

public class PresenterFormatter {
    private final ICalendar calendar;
    private final AllRooms rooms;
    private StringBuilder grid;

    public PresenterFormatter(ICalendar calendar, AllRooms rooms){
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

    public StringBuilder formatedProposals(List<Proposal> proposals){
        System.out.println(proposals.toString());
        StringBuilder builder = new StringBuilder();
        builder.append("+-------------------------------------------------------------+\n");
        builder.append("| Salle   | Date            | Heure de début | Heure de fin |\n");
        builder.append("+-------------------------------------------------------------+\n");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH 'h'");
        for(int i = 0; i < 5; i++){
            String idRoom = proposals.get(i).idRoom();
            LocalDate date = proposals.get(i).date();
            String startTime = proposals.get(i).slot().start().format(timeFormatter);
            String endTime = proposals.get(i).slot().end().format(timeFormatter);
            builder.append(String.format("| %-7s | %-15s | %-16s | %-12s |\n", idRoom, date, startTime, endTime));
        }
        builder.append("+-------------------------------------------------------------+\n");
        return builder;
    }
    public LocalDate formatedDate(String date){
        String [] valeurs = date.split("-");
        int year = Integer.parseInt(valeurs[0].trim());
        int month = Integer.parseInt(valeurs[1].trim());
        int day = Integer.parseInt(valeurs[2].trim());
        return LocalDate.of(year, month, day);
    }

    public StringBuilder formatEvent(ReservationDatas reservationDatas){
        StringBuilder builder = new StringBuilder();
        String room = "Salle : " + reservationDatas.room()+"\n";
        builder.append(room);
        String date = "Date : "+ reservationDatas.date() + " de "
                + reservationDatas.slot().start() + " à "
                + reservationDatas.slot().end()+"\n";
        builder.append(date);
        String description = "Description : "+reservationDatas.description()+"\n";
        builder.append(description);
        String user = "Responsable : "+reservationDatas.user();
        builder.append(user);
        return builder;
    }

    public StringBuilder getGrid() {
        return grid;
    }
}
