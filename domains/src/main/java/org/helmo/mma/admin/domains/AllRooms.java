package org.helmo.mma.admin.domains;

import org.helmo.mma.admin.domains.services.IRoomRepository;

import java.util.List;

/**
 * This class load all rooms
 */
public class AllRooms {
    private List<Room> rooms;

    /**
     * Constructor
     * @param repository : the csv repository
     */
    public AllRooms(IRoomRepository repository){
        this.rooms = repository.getAllRooms();
    }

    /**
     * This method find a room by name.
     * @param name : name, the name of the room you are finding
     * @return : the room if it's exists, null else
     */
    public Room getRoomByName(String name) {
        for (Room room : rooms) {
            if (room.getName().equalsIgnoreCase(name)) {
                return room;
            }
        }
        return null;
    }

    /**
     * This method return the number of rooms
     * @return : a number of rooms
     */
    public int roomsNumbers(){
        return rooms.size();
    }

    public List<Room> getRooms() {
        return rooms;
    }
}
