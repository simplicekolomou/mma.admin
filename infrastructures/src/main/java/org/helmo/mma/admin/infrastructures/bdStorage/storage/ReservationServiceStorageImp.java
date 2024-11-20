package org.helmo.mma.admin.infrastructures.bdStorage.storage;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.interfacesDao.ReservationServicesDao;
import org.helmo.mma.admin.domains.services.IReservationAndServiceStorage;
import org.helmo.mma.admin.infrastructures.bdStorage.daos.ReservationsServicesDaoImp;

import java.sql.Connection;

public class ReservationServiceStorageImp implements IReservationAndServiceStorage {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Connection connection;
    private final ReservationServicesDao reservationServicesDao;

    public ReservationServiceStorageImp(Connection connection) {
        this.reservationServicesDao = new ReservationsServicesDaoImp(connection);
        this.connection = connection;
    }
    @Override
    public ReservationServicesDao getReservationServicesDao() {
        return reservationServicesDao;
    }
    @Override
    public void beginTransaction() {
        try {
            connection.setAutoCommit(false);
        } catch (Exception e) {
            LOGGER.info(e.getMessage());
        }
    }

    @Override
    public void commitTransaction() {
        try {
            connection.commit();
            connection.setAutoCommit(true);
        } catch (Exception e) {
            LOGGER.info(e.getMessage());
        }
    }

    @Override
    public void rollbackTransaction() {
        try {
            connection.rollback();
            connection.setAutoCommit(true);
        } catch (Exception e) {
            LOGGER.info(e.getMessage());
        }
    }
}
