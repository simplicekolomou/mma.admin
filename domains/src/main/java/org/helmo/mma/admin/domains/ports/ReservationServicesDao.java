package org.helmo.mma.admin.domains.ports;

import org.helmo.mma.admin.domains.entities.ReservationService;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public interface ReservationServicesDao {
    void createReservationService(Map<Integer, List<Integer>> services) throws SQLException;
    List<ReservationService> getReservationService() throws SQLException;
}
