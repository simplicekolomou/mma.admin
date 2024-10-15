package org.helmo.mma.admin.infrastructures;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.services.IRoomRepository;
import org.helmo.mma.admin.domains.Room;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * This class manages the reading of the csv file
 */
public class RoomRepository implements IRoomRepository {
    private static final Logger LOGGER = LogManager.getLogger();
    private final String path;
    private final List<Room> rooms = new ArrayList<>();

    /**
    * Constructor
     */
    public RoomRepository(String filePath) throws InvalidPathException {
        if (filePath != null && !filePath.isEmpty() && !filePath.isBlank()){
            path = filePath;
        }else {
            LOGGER.warn("argument requis dir manquant ou incorrect");
            throw new InvalidPathException("argument requis dir manquant ou incorrect");
        }
    }

    /**
    * This return all the rooms
     * @return : returns the list of rooms
     */
    @Override
    public List<Room> getAllRooms() {
        return new ArrayList<>(rooms);
    }

    /**
    * This method loads all the rooms in the csv file.
     */
    @Override
    public void loadRooms() {
        try(BufferedReader reader = Files.newBufferedReader(Paths.get(path))){
            reader.readLine();
            String line = reader.readLine();
            while (line  != null){
                String [] valeurs = line.split(",");
                if(valeurs.length > 2){
                    Room room = new Room(valeurs[0].trim(), valeurs[1].trim(), Integer.parseInt(valeurs[2].trim()));
                    rooms.add(room);
                }
                line = reader.readLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
