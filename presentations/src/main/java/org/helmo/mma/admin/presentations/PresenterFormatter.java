package org.helmo.mma.admin.presentations;

import org.helmo.mma.admin.domains.Proposal;
import org.helmo.mma.admin.domains.ReservationDatas;
import org.helmo.mma.admin.domains.ServiceDatas;
import org.helmo.mma.admin.domains.Slot;
import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.entities.Service;
import org.helmo.mma.admin.domains.ports.IMyCalendar;
import org.helmo.mma.admin.domains.ports.UserAndRoomDao;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * This class formats the grid before displaying it in the view.
 */
public class PresenterFormatter {
    private final IMyCalendar calendar;
    private final UserAndRoomDao<Room> rooms;

    /**
     * Constructor
     * @param calendar : the calendar
     * @param rooms : the rooms
     */
    public PresenterFormatter(IMyCalendar calendar, UserAndRoomDao<Room> rooms){
        this.calendar = calendar;
        this.rooms = rooms;
    }

    /**
     * This method formats the grid before displaying it in the view.
     * @param date : the date
     * @return : the formatted grid
     */
    public StringBuilder formatGrid(String date) {
        StringBuilder grid = new StringBuilder();
        Map<String, Map<Slot, Boolean>> receivedGrid = calendar.buildCalendar(LocalDate.parse(date), rooms.getAll());

        appendGridHeader(grid);
        appendGridRows(grid, receivedGrid);

        return grid;
    }

    private void appendGridHeader(StringBuilder grid) {
        grid.append("+-------+");
        grid.append("---+".repeat(18));
        grid.append("\n|Salle  |");
        formatSlotsBeforeDisplay(grid);
        grid.append("\n+-------+");
        grid.append("---+".repeat(18));
        grid.append("\n");
    }

    private void formatSlotsBeforeDisplay(StringBuilder grid) {
        for (Slot slot : calendar.getSlots()) {
            String timeString = slot.start().toString().substring(0, 5);
            String hour = timeString.substring(0, 2);
            String minute = timeString.substring(3, 5);
            if (!"00".equals(minute)) {
                grid.append("   |");
            } else {
                grid.append(String.format("%2sh|", hour));
            }
        }
    }

    private void appendGridRows(StringBuilder grid, Map<String, Map<Slot, Boolean>> receivedGrid) {
        for (Map.Entry<String, Map<Slot, Boolean>> row : receivedGrid.entrySet()) {
            String roomId = row.getKey();
            grid.append(String.format("| %-5s |", roomId));
            for (Slot slot : calendar.getSlots()) {
                boolean isAvailable = row.getValue().get(slot);
                String displayValue = isAvailable ? " " : "X";
                grid.append(String.format(" %s |", displayValue));
            }
            grid.append("\n+-------+");
            grid.append("---+".repeat(18));
            grid.append("\n");
        }
    }

    /**
     * This method formats the proposals before displaying them in the view.
     * @param proposals : the proposals list
     * @return : the formatted proposals
     */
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

    /**
     * This method formats the date before displaying it in the view.
     * @param date : the date
     * @return : the formatted date
     */
    public LocalDate formatedDate(String date){
        String [] valeurs = date.split("-");
        int year = Integer.parseInt(valeurs[0].trim());
        int month = Integer.parseInt(valeurs[1].trim());
        int day = Integer.parseInt(valeurs[2].trim());
        return LocalDate.of(year, month, day);
    }

    /**
     * This method formats the event before displaying it in the view.
     * @param reservationDatas : the reservation datas
     * @return : the formatted event
     */
    public StringBuilder formatReservation(ReservationDatas reservationDatas){
        StringBuilder builder = new StringBuilder();
        String room = "Salle : " + reservationDatas.room()+" (Capacity : "+reservationDatas.capacity()+")\n";
        builder.append(room);
        String date = "Date : "+ reservationDatas.date() + " de "
                + reservationDatas.slot().start() + " à "
                + reservationDatas.slot().end()+"\n";
        builder.append(date);
        String description = "Description : "+reservationDatas.description()+"\n";
        builder.append(description);
        String user = "Responsable : "+reservationDatas.user()+"\n";
        builder.append(user);
        formatReservationsServices(reservationDatas, builder);
        return builder;
    }

    private void formatReservationsServices(ReservationDatas reservationDatas, StringBuilder builder) {
        String services = "Services : ";
        if(reservationDatas.services().isEmpty()){
            services += "Aucun\n";
        }else {
            for(ServiceDatas data : reservationDatas.services()){
                services += data.description() + ", ";
            }
            if (services.endsWith(", ")) {
                services = services.substring(0, services.length() - 2);
            }
            services += "\n";
        }
        builder.append(services);
    }

    /**
     * This method formats the services before displaying them in the view.
     * @param allServices : the services list
     * @return : the formatted services
     */
    public StringBuilder formatedService(List<Service> allServices) {
        StringBuilder builder = new StringBuilder();
        builder.append("+----------------------------------------------+\n");
        builder.append("| Id | Description                             |\n");
        builder.append("+----------------------------------------------+\n");
        for (Service service : allServices) {
            builder.append(String.format("| %-2d | %s%-" + (39 - service.description().length()) + "s |\n", service.idService(), service.description(), ""));
        }
        builder.append("+----------------------------------------------+\n");
        return builder;
    }
}
