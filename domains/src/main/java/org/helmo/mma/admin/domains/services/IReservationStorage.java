package org.helmo.mma.admin.domains.services;

import org.helmo.mma.admin.domains.interfacesDao.ReservationsDao;

public interface IReservationStorage {
    ReservationsDao getReservationDao();
    void beginTransaction();
    void commitTransaction();
    void rollbackTransaction();
}
