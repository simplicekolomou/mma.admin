package org.helmo.mma.admin.domains.services;

import org.helmo.mma.admin.domains.Event;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public interface ICalendarRepository {
    public List<Event> loadEventsForToday() throws IOException;
    public void addEvent(Event event);
    public List<Event> loadEventForRoomDate(String idRoom, LocalDate date);
}
