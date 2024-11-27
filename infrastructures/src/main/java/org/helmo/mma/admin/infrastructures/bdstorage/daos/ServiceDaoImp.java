package org.helmo.mma.admin.infrastructures.bdstorage.daos;

import org.helmo.mma.admin.domains.entities.Service;
import org.helmo.mma.admin.domains.ports.ServiceDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * ServiceDaoImp class
 * This class implements the ServiceDao interface
 * It is used to interact with the database and get the services
 */
public class ServiceDaoImp implements ServiceDao {
    private final Connection connection;

    /**
     * Constructor
     * @param connection the connection to the database
     */
    public ServiceDaoImp(Connection connection) {
        this.connection = connection;
    }

    /**
     * Get a service by its id
     * @param id the id of the service
     * @return the service if it exists, null otherwise
     */
    @Override
    public Service getService(int id) {
        String query = "SELECT * FROM services WHERE id = ?";
        try(PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, id);
            try(ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return new Service(rs.getInt("id"), rs.getString("description"));
                }
            }catch (SQLException e){
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Service> getAllServices() {
        String query = "SELECT * FROM services";
        List<Service> services = new ArrayList<>();
        try(PreparedStatement statement = connection.prepareStatement(query)){
            try(ResultSet rs = statement.executeQuery()){
                while (rs.next()) {
                    services.add(new Service(rs.getInt("id"), rs.getString("description")));
                }
            }catch (SQLException e){
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return services;
    }
}
