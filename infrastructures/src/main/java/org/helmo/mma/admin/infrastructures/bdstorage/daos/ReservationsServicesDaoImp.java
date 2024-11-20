package org.helmo.mma.admin.infrastructures.bdstorage.daos;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.interfacesdao.ReservationServicesDao;
import org.helmo.mma.admin.domains.storageservices.ReservationAndService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReservationsServicesDaoImp implements ReservationServicesDao {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Connection connection;

    public ReservationsServicesDaoImp(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void createReservationService(int idReservation, int idService) {
        String query = "INSERT INTO reservations_services (id_reservation, id_service) VALUES (?, ?)";
        try(PreparedStatement statement = connection.prepareStatement(query)){
            statement.setInt(1, idReservation);
            statement.setInt(2, idService);
            statement.execute();
        }catch (SQLException e){
            LOGGER.error("Impossible de se connecter à la base de données."+e.getMessage());
        }
    }

    /*@Override
    public ReservationAndService getReservationService(int idReservation, int idService) {
        return null;
    }

    @Override
    public List<ReservationAndService> getAllReservationServices() {
        return new ArrayList<>();
    }*/
}
