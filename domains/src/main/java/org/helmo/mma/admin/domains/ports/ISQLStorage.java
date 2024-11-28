package org.helmo.mma.admin.domains.ports;

import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.entities.User;

/**
 * This interface is implemented by the SQLStorage class to provide
 * the necessary methods to interact with the database
 */
public interface ISQLStorage {

    /**
     * Getter for the reservation dao
     * @return the reservation dao
     */
    ReservationDao getReservationDao();

    /**
     * This method begins a transaction
     */
    void beginTransaction();

    /**
     * This method commits a transaction
     */
    void commitTransaction();

    /**
     * This method rolls back a transaction
     */
    void rollbackTransaction();

    /**
     * Getter for the user dao
     * @return the user dao
     */
    UserAndRoomDao<User> getUserDao();

    /**
     * Getter for the room dao
     * @return the room dao
     */
    UserAndRoomDao<Room> getRoomDao();

    /**
     * Getter for the service dao
     * @return the service dao
     */
    ServiceDao getServiceDao();

    /**
     * Getter for the reservation services dao
     * @return the reservation services dao
     */
    ReservationServicesDao getReservationServicesDao();
}
