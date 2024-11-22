package org.helmo.mma.admin.infrastructures.bdstorage.daos;

import org.helmo.mma.admin.domains.entities.Service;
import org.helmo.mma.admin.domains.ports.ServiceDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ServiceDaoImp implements ServiceDao {
    private final Connection connection;
    public ServiceDaoImp(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Service getService(int id) {
        String query = "SELECT * FROM services WHERE id = ?";
        try(PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, id);
            try(ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return new Service(rs.getInt("id_service"), rs.getString("description"));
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
