package org.helmo.mma.admin.domains.ports;

import org.helmo.mma.admin.domains.entities.ReservationService;
import org.helmo.mma.admin.domains.exceptions.ResourceNotAvailableException;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * This interface is implemented by the ReservationServicesDaoImpl class
 */
public interface ReservationServicesDao {

    /**
     * This method creates a reservation service.
     * @param services : the services
     * @throws ResourceNotAvailableException : the sql exception
     */
    void createReservationService(Map<Integer, List<Integer>> services) throws SQLException, ResourceNotAvailableException;

    /**
     * This method gets the reservation services.
     * @return the reservation services
     * @throws ResourceNotAvailableException : the sql exception
     */
    List<ReservationService> getReservationService() throws SQLException, ResourceNotAvailableException;
}
