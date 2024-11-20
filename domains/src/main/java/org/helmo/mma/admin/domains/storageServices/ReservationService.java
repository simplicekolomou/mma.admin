package org.helmo.mma.admin.domains.storageServices;

import org.helmo.mma.admin.domains.Reservation;
import org.helmo.mma.admin.domains.services.IStorageFactory;
import org.helmo.mma.admin.domains.services.IReservationService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class ReservationService implements IReservationService {
    private final IStorageFactory reservationFacotry;

    public ReservationService(IStorageFactory reservationFacotry) {
        this.reservationFacotry = reservationFacotry;
    }
    @Override
    public void createReservationService(Reservation reservation) {

    }

    @Override
    public Reservation getReservationService(LocalDate date, String idRoom, LocalTime starttime) {

        return null;
    }

    @Override
    public List<Reservation> getAllReservations() {
        return null;
    }
}
