package org.helmo.mma.admin.domains.services;

import org.helmo.mma.admin.domains.interfacesdao.ReservationServicesDao;

public interface IReservationAndServiceStorage {
    ReservationServicesDao getReservationServicesDao();
    void commitTransaction();
    void beginTransaction();
    void rollbackTransaction();
}
