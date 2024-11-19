package org.helmo.mma.admin.domains.services;
import org.helmo.mma.admin.domains.Slot;
import org.helmo.mma.admin.domains.entities.Event;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ICalendarRepository {
    List<Event> loadEventsForToday(LocalDate date) throws IOException;
    void addEvent(Event event);
    List<Event> loadRoomEventForADate(String idRoom, LocalDate date);
    Event getEvent(LocalDate date, String idRoom, LocalTime startTime);
}
