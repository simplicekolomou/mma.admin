package org.helmo.mma.admin.domains.services;

import org.helmo.mma.admin.domains.Event;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface ICalendarRepository {
    List<Event> loadEventsForToday(LocalDate date) throws IOException;
    void addEvent(Event event);
    List<Event> loadEventForRoomDate(String idRoom, LocalDate date);
    List<Event> getTodayEvents();
}
