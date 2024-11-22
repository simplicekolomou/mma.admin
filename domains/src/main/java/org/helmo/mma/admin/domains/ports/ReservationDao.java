package org.helmo.mma.admin.domains.ports;

import org.helmo.mma.admin.domains.entities.Reservation;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ReservationDao {
    void addReservation(Reservation reservation);
    List<Reservation> loadReservationForToday(LocalDate date);
    List<Reservation> loadRoomReservationForADate(String idRoom, LocalDate date);
    Reservation getReservation(LocalDate date, String idRoom, LocalTime startTime);
    int getLastReservationId();
}
