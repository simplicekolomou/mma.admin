package org.helmo.mma.admin.infrastructures.bdstorage.factories;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.services.IReservationAndServiceStorage;
import org.helmo.mma.admin.domains.services.IReservationStorage;
import org.helmo.mma.admin.domains.services.IStorageFactory;
import org.helmo.mma.admin.infrastructures.bdstorage.storage.ReservationStorageImp;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ReservationFacotry implements IStorageFactory {
    private static final Logger LOGGER = LogManager.getLogger();
    private final String url;
    private final String user;
    private final String password;

    public ReservationFacotry(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    @Override
    public IReservationStorage getReservationStorage() {
        try {
            Connection connection = DriverManager.getConnection(url, user, password);
            return new ReservationStorageImp(connection);
        } catch (SQLException e) {
            LOGGER.info("Impossible de créer le storage."+e.getMessage());
            throw new RuntimeException("Impossible de créer le storage.");
        }
    }

    @Override
    public IReservationAndServiceStorage getReservationAndServiceStorage() { return null;}
}
