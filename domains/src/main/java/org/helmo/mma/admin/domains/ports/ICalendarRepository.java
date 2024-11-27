package org.helmo.mma.admin.domains.ports;
import org.helmo.mma.admin.domains.ReservationAndServiceDatas;
import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.domains.exceptions.OccupiedException;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

public interface ICalendarRepository {
    List<Reservation> loadReservationForToday(LocalDate date) throws IOException;
    void addReservationAndServices(Reservation reservation, Set<Integer> selectedServices) throws OccupiedException;
    List<Reservation> loadRoomReservationForADate(String idRoom, LocalDate date);
    ReservationAndServiceDatas getReservationAndServices(LocalDate date, String idRoom, LocalTime startTime);
}
