package org.helmo.mma.admin.infrastructures.filestorage;
import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;

/**
 * This class parses elements to the Room type.
 */
public class RoomRepository extends CsvRepository<Room> {
    /**
     *
     * @param filePath : the file path
     * @throws InvalidPathException : may throw the InvalidPathException exception if the
     * file path is incorrect or is null
     */
    public RoomRepository(String filePath) throws InvalidPathException {
        super(filePath);
    }

    /**
     * This method parses the element passed in parameter to a Room.
     * @param line : the element to be parsed
     * @return : returns a Room
     */
    @Override
    public Room parseElement(String line) {
        String [] fields = line.split(",");
        Room room;
        int expectedLength = 3;
        if(fields.length == expectedLength){
            room = new Room(fields[0].trim(), fields[1].trim(), Integer.parseInt(fields[2].trim()));
        }else {
            throw new ArrayIndexOutOfBoundsException("Le nombre de colonne n'est pas correct");
        }
        return room;
    }
    @Override
    public Room getById(String id) {
        return getAll().stream().filter(room -> room.idRoom().equals(id)).findFirst().orElse(null);
    }
}
