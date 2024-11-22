package org.helmo.mma.admin.domains.ports;

import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.domains.exceptions.OccupiedException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface IReservationService {
    void addReservation(Reservation reservation) throws OccupiedException;
    List<Reservation> loadReservationForToday(LocalDate date);
    List<Reservation> loadRoomReservationForADate(String idRoom, LocalDate date);
    Reservation getReservation(LocalDate date, String idRoom, LocalTime startTime);
}
