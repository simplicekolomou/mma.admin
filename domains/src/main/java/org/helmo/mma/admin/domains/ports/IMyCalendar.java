package org.helmo.mma.admin.domains.ports;

import org.helmo.mma.admin.domains.ReservationAndServiceDatas;
import org.helmo.mma.admin.domains.Slot;
import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.domains.entities.Room;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

/**
 * This interface provides methods for managing the calendar.
 */
public interface IMyCalendar {
    Map<String, Map<Slot, Boolean>> buildCalendar(LocalDate date, List<Room> rooms);
    List<Slot> getSlots();
    ReservationAndServiceDatas searchReservation(LocalDate date, String idRoom, LocalTime startTime);
    boolean isRoomsAvailable(String idRoom, LocalDate date, Slot slot);
}
