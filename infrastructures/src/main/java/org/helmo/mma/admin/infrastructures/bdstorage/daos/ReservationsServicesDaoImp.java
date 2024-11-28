package org.helmo.mma.admin.infrastructures.bdstorage.daos;
import org.helmo.mma.admin.domains.entities.ReservationService;
import org.helmo.mma.admin.domains.exceptions.ResourceNotAvailableException;
import org.helmo.mma.admin.domains.ports.ReservationServicesDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * This class manages the reservations services in the database.
 */
public class ReservationsServicesDaoImp implements ReservationServicesDao {
    private final Connection connection;

    /**
     * Constructor
     * @param connection : the connection
     */
    public ReservationsServicesDaoImp(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void createReservationService(Map<Integer, List<Integer>> services) throws ResourceNotAvailableException {
        String query = "INSERT INTO reservations_services (id_reservation, id_service) VALUES (?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            for (Map.Entry<Integer, List<Integer>> entry : services.entrySet()) {
                for (Integer serviceId : entry.getValue()) {
                    statement.setInt(1, entry.getKey());
                    statement.setInt(2, serviceId);
                    statement.addBatch();
                }
            }
            statement.executeBatch();
        }catch (SQLException e){
            throw new ResourceNotAvailableException("Impossible de créer la réservation");
        }
    }

    @Override
    public List<ReservationService> getReservationService() throws ResourceNotAvailableException {
        String query = "SELECT * FROM reservations_services";
        List<ReservationService> reservationServices = new ArrayList<>();
        try(PreparedStatement statement = connection.prepareStatement(query)) {
            try(ResultSet resultSet = statement.executeQuery()){
                while (resultSet.next()) {
                    reservationServices.add(new ReservationService(
                            resultSet.getInt("id_reservation"),
                            resultSet.getInt("id_service")));
                }
            }catch (SQLException e){
                throw new ResourceNotAvailableException("Impossible de récupérer les réservations");
            }
        }catch (SQLException e){
            throw new ResourceNotAvailableException("Impossible de récupérer les réservations");
        }
        return reservationServices;
    }
}
