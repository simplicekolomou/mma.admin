package org.helmo.mma.admin.domains;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * This class manages rooms
 */
public class Room {
    private String id;
    private String name;
    private int capacity;

    /**
     * Constructor
     * @param id : the room id
     * @param name the room name
     * @param capacity the room capacity
     */
    public Room(String id, String name, int capacity){
        this.id = id;
        this.name = name;
        this.capacity = Math.max(capacity, 0);
    }

    /**
     * This method returns a list of the day's events
     * @return envents list of a room
     */
    public List<Event> getPlannedEventsForToday() {
        // Logique pour récupérer les événements planifiés pour aujourd'hui
        return new ArrayList<>();
    }

    /**
     * This method return true if this local is available, false else.
     * @param start : the stard time
     * @param end
     * @return
     */
    public boolean isAvailable(LocalDateTime start, LocalDateTime end) {
        // Logique pour vérifier si la salle est disponible entre start et end
        return false;
    }

    /*
    * This method return
     */
    public List<WorkingDaySlots> getAvailableTimeSlots() {
        // Logique pour calculer et retourner les créneaux disponibles
        // Exemple : vérifier les intervalles de temps entre les événements planifiés
        return new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCapacity() {
        return capacity;
    }

    @Override
    public String toString() {
        return "Room{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", capacity=" + capacity +
                '}';
    }
}
