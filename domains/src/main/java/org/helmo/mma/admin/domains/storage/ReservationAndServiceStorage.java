package org.helmo.mma.admin.domains.storage;

import java.sql.Connection;

public class ReservationAndServiceStorage {
    private final ReservationDao reservationDao;
    private final Connection connection;

    public ReservationAndServiceStorage(Connection connection) {
        this.reservationDao = new ReservationDaoImp(connection);
        this.connection = connection;
    }
}
