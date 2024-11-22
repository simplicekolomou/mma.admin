package org.helmo.mma.admin.infrastructures.bdstorage.daos;

import org.helmo.mma.admin.domains.entities.User;
import org.helmo.mma.admin.domains.ports.UserAndRoomDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDaoImp implements UserAndRoomDao<User> {
    private final Connection connection;
    public UserDaoImp(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<User> getAll() {
        List<User> users = new ArrayList<>();
        String query = "SELECT * FROM members";
        try(PreparedStatement statement = connection.prepareStatement(query)){
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                String name = rs.getString("first_name")+" "+rs.getString("last_name");
                users.add(new User(rs.getString("matricule"), name, rs.getString("email")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    @Override
    public User getById(String matricule) {
        String query = "SELECT * FROM members WHERE matricule = ?";
        try(PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, matricule);
            try(ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    String name = rs.getString("first_name")+" "+rs.getString("last_name");
                    return new User(rs.getString("matricule"), name, rs.getString("email"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
