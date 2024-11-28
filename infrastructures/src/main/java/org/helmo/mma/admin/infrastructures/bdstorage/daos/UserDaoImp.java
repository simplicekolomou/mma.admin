package org.helmo.mma.admin.infrastructures.bdstorage.daos;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.entities.User;
import org.helmo.mma.admin.domains.ports.UserAndRoomDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * This class is an implementation of the UserAndRoomDao interface
 * It is used to interact with the database and get the users
 */
public class UserDaoImp implements UserAndRoomDao<User> {
    private final Connection connection;
    private static final Logger LOGGER = LogManager.getLogger();

    /**
     * Constructor
     * @param connection the connection to the database
     */
    public UserDaoImp(Connection connection) {
        this.connection = connection;
    }

    /**
     * Get all users
     * @return a list of all users
     */
    @Override
    public List<User> getAll() {
        List<User> users = new ArrayList<>();
        String query = "SELECT * FROM members";
        try(PreparedStatement statement = connection.prepareStatement(query)){
            try(ResultSet rs = statement.executeQuery()){
                while (rs.next()) {
                    String name = rs.getString("first_name")+" "+rs.getString("last_name");
                    users.add(new User(name, rs.getString("matricule"), rs.getString("email")));
                }
            }catch (SQLException e){
                LOGGER.error("Erreur lors de l'exécution de la requête.", e);
            }
        } catch (SQLException e) {
            LOGGER.error("Impossible de charger les users", e);
        }
        return users;
    }

    /**
     * Get a user by his matricule
     * @param matricule the matricule of the user
     * @return the user if he exists, null otherwise
     */
    @Override
    public User getById(String matricule) {
        String query = "SELECT * FROM members WHERE matricule = ?";
        try(PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, matricule);
            try(ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    String name = rs.getString("first_name")+" "+rs.getString("last_name");
                    return new User(name, rs.getString("matricule"), rs.getString("email"));
                }
            }catch (SQLException e){
                LOGGER.error("Erreur lors de l'exécution de la requête.", e);
            }
        } catch (SQLException e) {
            LOGGER.error("Impossible de charger le user", e);
        }
        return null;
    }
}
