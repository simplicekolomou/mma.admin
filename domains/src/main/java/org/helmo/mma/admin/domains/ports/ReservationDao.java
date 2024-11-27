package org.helmo.mma.admin.domains.ports;

import org.helmo.mma.admin.domains.ReservationAndServiceDatas;
import org.helmo.mma.admin.domains.ReservationDatas;
import org.helmo.mma.admin.domains.entities.Reservation;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ReservationDao {
    void addReservation(Reservation reservation) throws SQLException;
    List<Reservation> loadReservationForToday(LocalDate date) throws SQLException;
    List<Reservation> loadRoomReservationForADate(String idRoom, LocalDate date) throws SQLException;
    ReservationAndServiceDatas getReservationAndServices(LocalDate date, String idRoom, LocalTime startTime) throws SQLException;
    int getLastReservationId() throws SQLException;
}
