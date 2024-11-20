package org.helmo.mma.admin.domains.storageservices;

import org.helmo.mma.admin.domains.Reservation;
import org.helmo.mma.admin.domains.services.IStorageFactory;
import org.helmo.mma.admin.domains.services.IReservationService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class ReservationAndService implements IReservationService {
    private final IStorageFactory reservationFacotry;

    public ReservationAndService(IStorageFactory reservationFacotry) {
        this.reservationFacotry = reservationFacotry;
    }

    @Override
    public void createReservation(Reservation reservation) {
        try{
            reservationFacotry.getReservationStorage().beginTransaction();
            int reservationId = reservationFacotry.getReservationStorage().getReservationDao().createReservation(reservation);
            reservationFacotry.getReservationAndServiceStorage().getReservationServicesDao().createReservationService(reservationId, reservation.idService());
            reservationFacotry.getReservationStorage().commitTransaction();
        }catch (Exception e){
            reservationFacotry.getReservationStorage().rollbackTransaction();
            e.printStackTrace();
        }
    }

    @Override
    public Reservation getReservation(LocalDate date, String idRoom, LocalTime starttime) {
        try {
            return reservationFacotry.getReservationStorage().getReservationDao().getReservation(date, idRoom, starttime);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Reservation> getAllReservations() {
        try {
            return reservationFacotry.getReservationStorage().getReservationDao().getAllReservations();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
