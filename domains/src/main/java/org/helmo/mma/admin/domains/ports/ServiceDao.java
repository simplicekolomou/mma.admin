package org.helmo.mma.admin.domains.ports;

import org.helmo.mma.admin.domains.entities.Service;

import java.util.List;

public interface ServiceDao {
    Service getService(int id);
    List<Service> getAllServices();
}
