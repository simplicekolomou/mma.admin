package org.helmo.mma.admin.infrastructures.fileStorage;

import org.helmo.mma.admin.domains.entities.Event;
import org.helmo.mma.admin.domains.services.ICalendarRepository;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * This class is responsible for managing the calendar repository.
 */
public class CalendarRepository implements ICalendarRepository {
    private final EventManager eventManager;

    /**
     * Constructor of the class CalendarRepository.
     * @param filePath the path of the file.
     * @throws InvalidPathException if the path is invalid.
     */
    public CalendarRepository(String filePath) throws InvalidPathException {
        this.eventManager = new EventManager(filePath);
    }

    /**
     * This methode is used to load all the events for today.
     * @param date the date.
     * @return a list of events.
     */
    @Override
    public List<Event> loadEventsForToday(LocalDate date) {
        return eventManager.loadEventsForToday(date);
    }

    /**
     * This methode is used to add an event.
     * @param event the event to be added.
     */
    @Override
    public void addEvent(Event event) {
        eventManager.addEvent(event);
    }

    /**
     * This method is used to load all the events for a room for a specific date.
     * @param idRoom : the id of the room.
     * @param date : the date.
     * @return : a list of today's events.
     */
    @Override
    public List<Event> loadRoomEventForADate(String idRoom, LocalDate date) {
        return eventManager.loadRoomEventForADate(idRoom, date);
    }

    /**
     * This method is used to get an event for a room for a specific date and start time.
     * @param date : the date.
     * @param idRoom : the id of the room.
     * @param startTime : the start time.
     * @return : an event if it exists, otherwise null.
     */
    @Override
    public Event getEvent(LocalDate date, String idRoom, LocalTime startTime) {
        return eventManager.getEvent(date, idRoom, startTime);
    }
}
