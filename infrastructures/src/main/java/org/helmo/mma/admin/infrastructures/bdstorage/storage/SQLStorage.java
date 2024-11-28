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

    /**
     * Getter for the user dao
     * @return the user dao
     */
    @Override
    public UserAndRoomDao<User> getUserDao() {
        return userDao;
    }

    /**
     * Getter for the room dao
     * @return the room dao
     */
    @Override
    public UserAndRoomDao<Room> getRoomDao() {
        return roomDao;
    }

    /**
     * Getter for the reservation services dao
     * @return the reservation services dao
     */
    @Override
    public ReservationServicesDao getReservationServicesDao() {
        return reservationServicesDao;
    }

    /**
     * Getter for the reservation dao
     * @return the reservation dao
     */
    @Override
    public ReservationDao getReservationDao() {
        return reservationDao;
    }

    /**
     * Getter for the service dao
     * @return the service dao
     */
    @Override
    public ServiceDao getServiceDao() {
        return serviceDao;
    }

    /**
     * This method begins a transaction
     */
    @Override
    public void beginTransaction() {
        try {
            connection.setAutoCommit(false);
        } catch (SQLException e) {
            LOGGER.info(e.getMessage());
        }
    }

    /**
     * This method commits a transaction
     */
    @Override
    public void commitTransaction() {
        try {
            connection.commit();
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            LOGGER.info(e.getMessage());
        }
    }

    /**
     * This method rolls back a transaction
     */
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
