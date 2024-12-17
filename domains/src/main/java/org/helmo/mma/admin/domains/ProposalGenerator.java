package org.helmo.mma.admin.domains;
import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.ports.IMyCalendar;
import org.helmo.mma.admin.domains.ports.IWorkingDaySlot;
import org.helmo.mma.admin.domains.ports.UserAndRoomDao;

import java.time.Duration;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * This class generates booking proposals for a given date, room,
 * duration and number of people.
 */

public class ProposalGenerator {
    private final IMyCalendar calendar;
    private final UserAndRoomDao<Room> rooms;
    private final IWorkingDaySlot workingDaySlot;

    /**
     * Constructor
     * @param calendar : that day's calendar for rooms with a capacity equal to
     * or greater than the number of people.
     * @param rooms : an instance of roomRepository, which loads all the rooms.
     * @param workingDaySlot : an instance of WorkingDaySlots that generates time slots..
     */
    public ProposalGenerator(IMyCalendar calendar, IWorkingDaySlot workingDaySlot, UserAndRoomDao<Room> rooms) {
        this.calendar = calendar;
        this.workingDaySlot = workingDaySlot;
        this.rooms = rooms;
    }

    private List<Room> sufficientCapacities(int nbPerson){
        List<Room> sufficientCapacities = new ArrayList<>();
        for(Room room:rooms.getAll()){
            if(room.capacity() >= nbPerson){
                sufficientCapacities.add(room);
            }
        }
        return sufficientCapacities;
    }

    /**
     *This method searches for rooms with a capacity equal
     *  to or greater than the number of people.
     * @param nbPerson : number of reservation participants
     * @param requestedDate : reservation date
     * @param daysToCheck : the number of days to extend the search after the desired date.
     * @return : return a Map<Room, Map<LocalDate, List<Slot>>> containing available rooms with sufficient capacity.
     */
    private Map<Room, Map<LocalDate, List<Slot>>> findAvailableRoomsWithCapacityGreaterOrEqualToNbPerson(int nbPerson, LocalDate requestedDate, int daysToCheck) {
        List<Room> sufficientCapacityRooms = sufficientCapacities(nbPerson);
        Map<Room, Map<LocalDate, List<Slot>>> roomAndAvailabilities = new HashMap<>();

        for (Room room : sufficientCapacityRooms) {
            Map<LocalDate, List<Slot>> availableSlotsAtDate = findAvailableSlotsForRoom(room, requestedDate, daysToCheck);
            roomAndAvailabilities.put(room, availableSlotsAtDate);
        }
        return roomAndAvailabilities;
    }

    private Map<LocalDate, List<Slot>> findAvailableSlotsForRoom(Room room, LocalDate requestedDate, int daysToCheck) {
        Map<LocalDate, List<Slot>> availableSlotsAtDate = new HashMap<>();
        for (int i = 0; i < daysToCheck; i++) {
            LocalDate checkDate = requestedDate.plusDays(i);
            List<Slot> availableSlots = findAvailableSlotsAtDate(room.idRoom(), checkDate);
            availableSlotsAtDate.put(checkDate, availableSlots);
        }
        return availableSlotsAtDate;
    }

    private List<Slot> findAvailableSlotsAtDate(String idRoom, LocalDate checkDate) {
        List<Slot> availableSlots = new ArrayList<>();
        for (Slot slot : workingDaySlot.generateSlots()) {
            if (calendar.isRoomsAvailable(idRoom, checkDate, slot, calendar.loadReservationByRoom(rooms.getAll(), checkDate).get(idRoom))) {
                availableSlots.add(slot);
            }
        }
        return availableSlots;
    }


    /**
     * This method calculates the number of slots in a duration.
     * @param duration : the duration
     * @return : return an integer which is the number of slots
     * in the duration passed in parameter.
     */
    public int numberOfSlots(Duration duration){
        long totalDuration = duration.toMinutes();
        return (int) (totalDuration / 30);
    }

    /**
     * This method generates booking proposals for the user based
     * on the number of people for a given date.
     * @param nbPerson : the number of participants in the reservation
     * @param requestedDate : the date for which you wish to reserve
     * @param duration : duration of reservation
     * @return : the list of the 5 best proposals.
     */
    public List<Proposal> generateProposals(int nbPerson, LocalDate requestedDate, Duration duration) {
        int daysToCheck = 3;

        Map<Room, Map<LocalDate, List<Slot>>> roomAndAvailabilities = findAvailableRoomsWithCapacityGreaterOrEqualToNbPerson(nbPerson, requestedDate, daysToCheck);
        List<Proposal> proposals = new ArrayList<>();

        for (Map.Entry<Room, Map<LocalDate, List<Slot>>> roomEntry : roomAndAvailabilities.entrySet()) {
            Room room = roomEntry.getKey();
            String idRoom = room.idRoom();
            Map<LocalDate, List<Slot>> dateSlots = roomEntry.getValue();

            for (Map.Entry<LocalDate, List<Slot>> dateEntry : dateSlots.entrySet()) {
                LocalDate date = dateEntry.getKey();
                List<Slot> slots = dateEntry.getValue();
                generateProposalsForDate(proposals, idRoom, date, slots, new ProposalRequest(date, duration, nbPerson, room.capacity()));
            }
        }

        Collections.sort(proposals);
        return proposals;
    }

    private void generateProposalsForDate(List<Proposal> proposals, String idRoom, LocalDate date, List<Slot> slots,
                                          ProposalRequest request) {
        for (int i = 0; i < slots.size(); i++) {
            List<Slot> consecutiveSlots = getConsecutiveSlots(slots, i);
            Duration totalAvailability = calculateTotalAvailability(consecutiveSlots);

            if (totalAvailability.compareTo(request.duration()) >= 0) {
                Slot startSlot = consecutiveSlots.get(0);
                Slot endSlot = consecutiveSlots.get(consecutiveSlots.size() - 1);
                double score = calculateScore(request, date, totalAvailability);
                Proposal proposal = new Proposal(idRoom, date, new Slot(startSlot.start(), endSlot.end()), score);
                proposals.add(proposal);

                i += consecutiveSlots.size() - 1;
            }
        }
    }

    private List<Slot> getConsecutiveSlots(List<Slot> slots, int startIndex) {
        List<Slot> consecutiveSlots = new ArrayList<>();
        Slot currentSlot = slots.get(startIndex);
        consecutiveSlots.add(currentSlot);

        for (int j = startIndex + 1; j < slots.size(); j++) {
            Slot nextSlot = slots.get(j);
            if (!currentSlot.end().equals(nextSlot.start())) {
                break;
            }
            consecutiveSlots.add(nextSlot);
            currentSlot = nextSlot;
        }

        return consecutiveSlots;
    }

    private Duration calculateTotalAvailability(List<Slot> consecutiveSlots) {
        Slot startSlot = consecutiveSlots.get(0);
        Slot endSlot = consecutiveSlots.get(consecutiveSlots.size() - 1);
        return Duration.between(startSlot.start(), endSlot.end());
    }

    /**
     * This method calculates the score of a proposal.
     * @param request : the request
     * @param availableDate : the date of availability
     * @param availableDuration : the duration of availability
     * @return : the score of the proposal
     */

    public double calculateScore(ProposalRequest request, LocalDate availableDate, Duration availableDuration) {
        // Critère 1: Proximité de la date (plus c'est proche, mieux c'est)
        long dateDifference = ChronoUnit.DAYS.between(request.requestedDate(), availableDate);
        double dateScore = Math.max(0, 1.0 - (Math.abs(dateDifference) / 30.0));

        // Critère 2: Proximité de la durée
        long durationDifference = Math.abs(request.duration().toMinutes() - availableDuration.toMinutes());
        double durationScore = Math.max(0, 1.0 - (durationDifference / (double) request.duration().toMinutes()));

        // Critère 3: Capacité de la salle
        int capacityDifference = Math.abs(request.nbPerson() - request.capacity());
        double capacityScore;
        if(capacityDifference <= (request.capacity() * 0.1)){
            capacityScore = 1.;
        }else {
            capacityScore = Math.max(0, 1.0 - (capacityDifference / (double) request.capacity()));
        }

        // Pondération des scores
        return (0.5 * dateScore) + (0.2 * durationScore) + (0.3 * capacityScore);
    }


}
