package org.helmo.mma.admin.domains.ports;

import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.entities.User;

import java.io.Closeable;

public interface ISQLStorage {
    ReservationDao getReservationDao();
    void beginTransaction();
    void commitTransaction();
    void rollbackTransaction();
    UserAndRoomDao<User> getUserDao();
    UserAndRoomDao<Room> getRoomDao();
    ServiceDao getServiceDao();
    ReservationServicesDao getReservationServicesDao();
}
