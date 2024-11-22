package org.helmo.mma.admin.infrastructures.bdstorage.daos;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.ports.ReservationServicesDao;
import org.helmo.mma.admin.domains.services.ReservationAndService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Map;

public class ReservationsServicesDaoImp implements ReservationServicesDao {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Connection connection;

    public ReservationsServicesDaoImp(Connection connection) {
        this.connection = connection;
    }

    public void createReservationService(Map<Integer, Integer> services) {
        String query = "INSERT INTO reservations_services (id_reservation, id_service) VALUES (?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            for (Map.Entry<Integer, Integer> entry : services.entrySet()) {
                statement.setInt(1, entry.getKey());
                statement.setInt(2, entry.getValue());
                statement.addBatch();
            }
            statement.executeBatch();
        } catch (SQLException e) {
            LOGGER.error("Impossible de se connecter à la base de données." + e.getMessage());
        }
    }

    @Override
    public ReservationAndService getReservationService(int idReservation, int idService) {
        return null;
    }

    /*@Override
    public List<ReservationAndService> getAllReservationServices() {
        return new ArrayList<>();
    }*/
}
