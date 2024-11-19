package org.helmo.mma.admin.infrastructures;

import org.helmo.mma.admin.domains.entities.Event;
import org.helmo.mma.admin.domains.services.ICalendarRepository;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class CalendarRepository implements ICalendarRepository {
    private final EventManager eventManager;

    public CalendarRepository(String filePath) throws InvalidPathException {
        this.eventManager = new EventManager(filePath);
    }
    @Override
    public List<Event> loadEventsForToday(LocalDate date) {
        return eventManager.loadEventsForToday(date);
    }

    @Override
    public void addEvent(Event event) {
        eventManager.addEvent(event);
    }

    @Override
    public List<Event> loadRoomEventForADate(String idRoom, LocalDate date) {
        return eventManager.loadRoomEventForADate(idRoom, date);
    }

    @Override
    public Event getEvent(LocalDate date, String idRoom, LocalTime startTime) {
        return eventManager.getEvent(date, idRoom, startTime);
    }
}
