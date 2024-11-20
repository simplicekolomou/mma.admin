package org.helmo.mma.admin.domains.services;

public interface IStorageFactory {
    IReservationStorage getReservationStorage();
    IReservationAndServiceStorage getReservationAndServiceStorage();
}
