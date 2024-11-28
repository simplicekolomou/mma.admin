package org.helmo.mma.admin.domains.ports;

import org.helmo.mma.admin.domains.entities.Service;

import java.util.List;

/**
 * This interface is implemented by the ServiceDaoImpl class
 * to provide the methods to access the database.
 */
public interface ServiceDao {

    /**
     * Get a service by its id
     * @param id the id of the service
     * @return the service if it exists, null otherwise
     */
    Service getService(int id);

    /**
     * This method returns the list of all services.
     * @return : the list of all services.
     */
    List<Service> getAllServices();
}
