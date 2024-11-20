package org.helmo.mma.admin.domains.interfacesdao;

import org.helmo.mma.admin.domains.Reservation;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ReservationsDao {
    int createReservation(Reservation reservation);
    Reservation getReservation(LocalDate date, String idRoom, LocalTime starttime);
    List<Reservation> getAllReservations();
}
