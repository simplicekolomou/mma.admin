package org.helmo.mma.admin.domains.services;

import org.helmo.mma.admin.domains.entities.Event;
import org.helmo.mma.admin.domains.ReservationRequest;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface IReservationRepository {
    void addReservation(Event reservation);
    boolean validateReservation(Event reservation);
    void removeReservation(Event reservation);
    List<Event> getAllReservation();
    List<Event> getReservationByRoomAndDate(String idRoom, LocalDate date);
    boolean isRoomAvailable(String idRoom, LocalDate date, LocalTime startTime, LocalTime endTime);
    boolean hasConflictingReservations(ReservationRequest request);
}
