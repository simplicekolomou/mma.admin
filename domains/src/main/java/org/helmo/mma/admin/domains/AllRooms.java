package org.helmo.mma.admin.domains;

import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.services.ICSVRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * This class loads all rooms.
 * It allows this list to be accessed by other objects in the application.
 */
public class AllRooms {
    private final List<Room> rooms;

    /**
     * Constructor
     * @param repository : room repository. It loads all the rooms in the csv file.
     */
    public AllRooms(ICSVRepository<Room> repository){
        this.rooms = repository.load();
    }

    /**
     * This method returns the number of rooms in the file.
     * @return : an integer that represent the number of rooms
     */
    public int roomsNumbers(){
        return rooms.size();
    }

    /**
     * @return : the list of rooms
     */
    public List<Room> getRooms() {
        return new ArrayList<>(rooms);
    }

    /**
     * This method searches for a room by id
     * @param id : id searched
     * @return : returns the room if a room with id {id} is found in the file, null otherwise.
     */
    public Room getRoomById(String id) {
        for(Room room:rooms){
            if(room.idRoom().equals(id)){
                return room;
            }
        }
        return null;
    }

    /**
     * This method searches for a room by name
     * @param name : name searched
     * @return : returns the room if a room with name is found in the file, null otherwise.
     */
    public Room getRoomByName(String name) {
        for(Room room:rooms){
            if(room.name().equals(name)){
                return room;
            }
        }
        return null;
    }
}
