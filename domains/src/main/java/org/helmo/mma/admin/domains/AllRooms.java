package org.helmo.mma.admin.domains;

import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.services.ICSVRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * This class load all rooms
 */
public class AllRooms {
    private final List<Room> rooms;

    /**
     * Constructor
     * @param repository : the csv repository
     */
    public AllRooms(ICSVRepository<Room> repository){
        this.rooms = repository.load();
    }

    /**
     * This method return the number of rooms
     * @return : a number of rooms
     */
    public int roomsNumbers(){
        return rooms.size();
    }

    public List<Room> getRooms() {
        return new ArrayList<>(rooms);
    }

    public Room getRoomById(String id) {
        for(Room room:rooms){
            if(room.idRoom().equals(id)){
                return room;
            }
        }
        return null;
    }
}
