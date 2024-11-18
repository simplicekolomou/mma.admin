package org.helmo.mma.admin.presentations;

import org.helmo.mma.admin.domains.AllRooms;
import org.helmo.mma.admin.domains.Proposal;
import org.helmo.mma.admin.domains.ReservationDatas;
import org.helmo.mma.admin.domains.Slot;
import org.helmo.mma.admin.domains.services.IMyCalendar;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class PresenterFormatter {
    private final IMyCalendar calendar;
    private final AllRooms rooms;

    public PresenterFormatter(IMyCalendar calendar, AllRooms rooms){
        this.calendar = calendar;
        this.rooms = rooms;
    }

    /**
     * This method formats the grid before displaying it in the view.
     */
    public StringBuilder formatGrid(String date) {
        StringBuilder grid = new StringBuilder();
        Map<String, Map<Slot, Boolean>> receivedGrid = calendar.buildCalendar(LocalDate.parse(date), rooms.getRooms());
        initializeGrid();

        appendHeaderRow(grid);
        appendRoomAvailabilityRows(receivedGrid, grid);

        return grid;
    }

    private void initializeGrid() {
        int cellWidth = 5;
        String columnSeparator = "|";
        String lineSeparator = "\n";

        StringBuilder grid = new StringBuilder();
        String topBorder = generateRowDivider(cellWidth, calendar.getSlots().size() + 1, columnSeparator);
        grid.append(topBorder).append(lineSeparator);
    }

    private void appendHeaderRow(StringBuilder grid) {
        int cellWidth = 5;
        String columnSeparator = "|";
        String lineSeparator = "\n";

        grid.append(columnSeparator).append(padRight("Salle", cellWidth));
        for (Slot slot : calendar.getSlots()) {
            String formattedSlot = formatSlot(slot);
            grid.append(columnSeparator).append(padRight(formattedSlot, cellWidth));
        }
        grid.append(columnSeparator).append(lineSeparator);

        // Séparateur pour l'en-tête
        String rowDivider = generateRowDivider(cellWidth, calendar.getSlots().size() + 1, columnSeparator);
        grid.append(rowDivider).append(lineSeparator);
    }
    private void appendRoomAvailabilityRows(Map<String, Map<Slot, Boolean>> receivedGrid, StringBuilder grid) {
        int cellWidth = 5;
        String columnSeparator = "|";
        String lineSeparator = "\n";
        String rowDivider = generateRowDivider(cellWidth, calendar.getSlots().size() + 1, columnSeparator);

        for (Map.Entry<String, Map<Slot, Boolean>> row : receivedGrid.entrySet()) {
            String roomId = row.getKey();
            grid.append(columnSeparator).append(padRight(roomId, cellWidth));

            for (Slot slot : calendar.getSlots()) {
                boolean isAvailable = row.getValue().get(slot);
                String displayValue = isAvailable ? "  " : "  X ";
                grid.append(columnSeparator).append(padRight(displayValue, cellWidth));
            }
            grid.append(columnSeparator).append(lineSeparator).append(rowDivider).append(lineSeparator);
        }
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
        if ("00".equals(minute)) {
            // Si c'est une heure pleine
            return hour + "h";
        } else {
            // Ne rien afficher pour les demi-heures, mais laisser la colonne
            return "";
        }
    }

    public StringBuilder formatedProposals(List<Proposal> proposals) {
        StringBuilder builder = new StringBuilder();
        appendProposalHeader(builder);
        appendProposalRows(builder, proposals);
        appendFooter(builder);
        return builder;
    }

    private void appendProposalHeader(StringBuilder builder) {
        builder.append("+-------------------------------------------------------------+\n");
        builder.append("| Salle   | Date            | Heure de début | Heure de fin |\n");
        builder.append("+-------------------------------------------------------------+\n");
    }

    private void appendProposalRows(StringBuilder builder, List<Proposal> proposals) {
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH 'h'");
        int rowsToDisplay = Math.min(proposals.size(), 5);

        for (int i = 0; i < rowsToDisplay; i++) {
            Proposal proposal = proposals.get(i);
            String idRoom = proposal.idRoom();
            LocalDate date = proposal.date();
            String startTime = proposal.slot().start().format(timeFormatter);
            String endTime = proposal.slot().end().format(timeFormatter);

            builder.append(String.format("| %-7s | %-15s | %-16s | %-12s |\n", idRoom, date, startTime, endTime));
        }
    }

    private void appendFooter(StringBuilder builder) {
        builder.append("+-------------------------------------------------------------+\n");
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
}
