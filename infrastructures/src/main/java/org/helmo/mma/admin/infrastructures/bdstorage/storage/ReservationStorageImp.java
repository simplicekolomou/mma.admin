package org.helmo.mma.admin.infrastructures.bdstorage.storage;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.interfacesdao.ReservationsDao;
import org.helmo.mma.admin.domains.services.IReservationStorage;
import org.helmo.mma.admin.infrastructures.bdstorage.daos.ReservationsDaoImp;

import java.sql.Connection;

public class ReservationStorageImp implements IReservationStorage {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Connection connection;
    private final ReservationsDao reservationDao;
    public ReservationStorageImp(Connection connection) {
        this.reservationDao = new ReservationsDaoImp(connection);
        this.connection = connection;
    }
    @Override
    public ReservationsDao getReservationDao() {
        return reservationDao;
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
