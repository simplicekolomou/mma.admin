package org.helmo.mma.admin.domains.services;

import org.helmo.mma.admin.domains.interfacesdao.ReservationsDao;

public interface IReservationStorage {
    ReservationsDao getReservationDao();
    void beginTransaction();
    void commitTransaction();
    void rollbackTransaction();
}
