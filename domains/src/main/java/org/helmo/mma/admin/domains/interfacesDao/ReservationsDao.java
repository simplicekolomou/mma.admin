package org.helmo.mma.admin.domains.interfacesDao;

import org.helmo.mma.admin.domains.Reservation;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ReservationsDao {
    void createReservation(Reservation reservation);
    Reservation getReservation(LocalDate date, String idRoom, LocalTime starttime, LocalTime endtime);
    List<Reservation> getAllReservations();
}
