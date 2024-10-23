package org.helmo.mma.admin.infrastructures;
import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;

/**
 * This class manages the reading of the csv file
 */
public class RoomRepository extends CsvRepository<Room> {

    /**
    * Constructor
     */
    public RoomRepository(String filePath) throws InvalidPathException {
        super(filePath);
    }

    /**
    * This method loads all the rooms in the csv file.
     */
    @Override
    public Room parseElement(String line) {
        String [] fields = line.split(",");
        Room room = null;
        if(fields.length > 2){
            room = new Room(fields[0].trim(), fields[1].trim(), Integer.parseInt(fields[2].trim()));
        }
        return room;
    }
}
