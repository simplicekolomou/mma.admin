package org.helmo.mma.admin.domains.services;

import org.helmo.mma.admin.domains.Reservation;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface IReservationService {
    void createReservationService(Reservation reservation);
    Reservation getReservationService(LocalDate date, String idRoom, LocalTime starttime);
    List<Reservation> getAllReservations();
}
