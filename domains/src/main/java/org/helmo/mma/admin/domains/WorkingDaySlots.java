package org.helmo.mma.admin.domains;

import org.helmo.mma.admin.domains.services.IWoringDaySlot;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * This class manages working day slots
 */
public class WorkingDaySlots implements IWoringDaySlot {
    private LocalDate date;
    private final List<Room> rooms;
    private final List<Slot> slots;

    /**
     * Constructor
     * @param date : the date for which availability is displayed
     * @param rooms : the list of rooms
     */
    public WorkingDaySlots(LocalDate date, List<Room> rooms){
        this.date = date;
        this.rooms = rooms;
        this.slots = new ArrayList<>();
        generateSlots();
    }

    /**
     * This method constructs the room availability grid.
     */
    @Override
    public List<List<String>> buildSlotsGrid(){
        List<List<String>> availabilityGrid = new ArrayList<>();
        List<String> timeRow = new ArrayList<>();
        timeRow.add("Salle");
        for (Slot slot : slots) {
            String formattedSlot = formatSlot(slot);
            timeRow.add(formattedSlot);
        }
        availabilityGrid.add(timeRow);
        buildRoomsAvailabilities(availabilityGrid, date);
        return availabilityGrid;
    }

    private void buildRoomsAvailabilities(List<List<String>> availabilityGrid, LocalDate date) {
        for (Room room : rooms) {
            List<String> roomAvailability = new ArrayList<>();
            roomAvailability.add(room.getId());
            for (int i = 0; i < slots.size(); i++) {
                roomAvailability.add(" ");//TODO vérifier si la salle est occupée X(\u274C) et espace sinon
            }
            availabilityGrid.add(roomAvailability);
        }
    }

    private String formatSlot(Slot slot) {
        String timeString = slot.begin().toString().substring(0, 5);
        String hour = timeString.substring(0, 2);
        String minute = timeString.substring(3, 5);

        if (minute.equals("00")) {
            return hour + "h";
        } else {
            return hour + "h30";
        }
    }

    /**
     * This method generates an ordered collection of 30-minute periods,
     * including a start and end time.
     */
    @Override
    public void generateSlots(){
        LocalTime startTime = LocalTime.of(8, 0);
        int NB_SOLOTS = 18;
        for(int i = 0; i < NB_SOLOTS; i++){
            LocalTime endTime = startTime.plusMinutes(30);
            slots.add(new Slot(startTime, endTime));
            startTime = endTime;
        }
    }

    public List<Slot> getSlots() {
        return new ArrayList<>(slots);
    }

    /**
     * This méthod returns working day slot date
     * @return date
     */
    @Override
    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }
}
