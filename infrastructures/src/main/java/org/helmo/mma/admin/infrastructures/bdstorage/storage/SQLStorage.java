package org.helmo.mma.admin.infrastructures.bdstorage.storage;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.entities.User;
import org.helmo.mma.admin.domains.ports.*;
import org.helmo.mma.admin.infrastructures.bdstorage.daos.*;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * This class is an implementation of the ISQLStorage interface
 * It is used to interact with the database
 */
public class SQLStorage implements ISQLStorage {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Connection connection;
    private final UserAndRoomDao<User> userDao;
    private final UserAndRoomDao<Room> roomDao;
    private final ReservationServicesDao reservationServicesDao;
    private final ReservationDao reservationDao;
    private final ServiceDao serviceDao;

    /**
     * Constructor
     * @param connection the connection to the database
     */
    public SQLStorage(Connection connection) {
        this.connection = connection;
        this.userDao = new UserDaoImp(connection);
        this.roomDao = new RoomDaoImp(connection);
        this.reservationServicesDao = new ReservationsServicesDaoImp(connection);
        this.reservationDao = new ReservationsDaoImp(connection);
        this.serviceDao = new ServiceDaoImp(connection);
    }

    @Override
    public UserAndRoomDao<User> getUserDao() {
        return userDao;
    }

    @Override
    public UserAndRoomDao<Room> getRoomDao() {
        return roomDao;
    }

    @Override
    public ReservationServicesDao getReservationServicesDao() {
        return reservationServicesDao;
    }

    @Override
    public ReservationDao getReservationDao() {
        return reservationDao;
    }

    @Override
    public ServiceDao getServiceDao() {
        return serviceDao;
    }

    @Override
    public void beginTransaction() {
        try {
            connection.setAutoCommit(false);
        } catch (SQLException e) {
            LOGGER.info(e.getMessage());
        }
    }

    @Override
    public void commitTransaction() {
        try {
            connection.commit();
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            LOGGER.info(e.getMessage());
        }
    }

    @Override
    public void rollbackTransaction() {
        try {
            connection.rollback();
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            LOGGER.info(e.getMessage());
        }
    }
}
