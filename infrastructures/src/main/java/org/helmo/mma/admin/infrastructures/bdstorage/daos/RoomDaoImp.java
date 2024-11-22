package org.helmo.mma.admin.infrastructures.bdstorage.daos;

import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.ports.UserAndRoomDao;
import org.helmo.mma.admin.infrastructures.filestorage.CsvRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomDaoImp implements UserAndRoomDao<Room> {
    private final Connection connection;
    public RoomDaoImp(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<Room> getAll() {
        List<Room> rooms = new ArrayList<>();
        String query = "SELECT * FROM rooms";
        try(PreparedStatement statement = connection.prepareStatement(query)){
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                rooms.add(new Room(rs.getString("id_room"), rs.getString("name"), rs.getInt("capacity")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rooms;
    }

    @Override
    public Room getById(String idRoom) {
        String query = "SELECT * FROM rooms WHERE id_room = ?";
        try(PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, idRoom);
            try(ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return new Room(rs.getString("id_room"), rs.getString("name"), rs.getInt("capacity"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
