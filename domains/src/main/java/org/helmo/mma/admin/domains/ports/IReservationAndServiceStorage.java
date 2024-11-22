package org.helmo.mma.admin.domains.ports;

public interface IReservationAndServiceStorage {
    ReservationServicesDao getReservationServicesDao();
    void commitTransaction();
    void beginTransaction();
    void rollbackTransaction();
}
