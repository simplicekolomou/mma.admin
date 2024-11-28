package org.helmo.mma.admin.infrastructures.bdstorage.daos;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.ports.UserAndRoomDao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * This class is an implementation of the UserAndRoomDao interface
 * It is used to interact with the database and get the rooms
 */
public class RoomDaoImp implements UserAndRoomDao<Room> {
    private final Connection connection;
    private static final Logger LOGGER = LogManager.getLogger();

    /**
     * Constructor
     * @param connection the connection to the database
     */
    public RoomDaoImp(Connection connection) {
        this.connection = connection;
    }

    /**
     * Get all the rooms from the database
     * @return a list of rooms
     */
    @Override
    public List<Room> getAll() {
        List<Room> rooms = new ArrayList<>();
        String query = "SELECT * FROM rooms";
        try(PreparedStatement statement = connection.prepareStatement(query)){
            try(ResultSet rs = statement.executeQuery()){
                while (rs.next()) {
                    rooms.add(new Room(rs.getString("id_room"), rs.getString("name"), rs.getInt("capacity")));
                }
            }catch (SQLException e) {
                LOGGER.error("Erreur lors de l'exécution de la requête. ", e);
            }
        } catch (SQLException e) {
            LOGGER.error("Impossible de charger les salles. ", e);
        }
        return rooms;
    }

    /**
     * Get a room by its id
     * @param idRoom the id of the room
     * @return the room if it exists, null otherwise
     */
    @Override
    public Room getById(String idRoom) {
        String query = "SELECT * FROM rooms WHERE id_room = ?";
        try(PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, idRoom);
            try(ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return new Room(rs.getString("id_room"), rs.getString("name"), rs.getInt("capacity"));
                }
            }catch (SQLException e) {
                LOGGER.error("Erreur lors de l'exécution de la requête. ", e);
            }
        } catch (SQLException e) {
            LOGGER.error("Impossible de charger la salle. ", e);
        }
        return null;
    }
}
