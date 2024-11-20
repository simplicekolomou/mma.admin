package org.helmo.mma.admin.infrastructures.filestorage;

import net.fortuna.ical4j.model.Property;
import net.fortuna.ical4j.model.component.VEvent;
import net.fortuna.ical4j.model.parameter.Cn;
import net.fortuna.ical4j.model.property.*;
import org.helmo.mma.admin.domains.Slot;
import org.helmo.mma.admin.domains.entities.Event;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * This class is responsible for managing the events.
 */
public class EventManager {
    private final CalendarManager calendarManager;

    /**
     * Constructor of the class EventManager.
     * @param filePath the path of the file.
     * @throws InvalidPathException if the path is invalid.
     */
    public EventManager(String filePath) throws InvalidPathException {
        this.calendarManager = new CalendarManager(filePath);
    }

    /**
     * This methode is used to load all the events for a room for a specific date.
     * @param idRoom the id of the room.
     * @param date the date.
     * @return a list of events.
     */
    public List<Event> loadRoomEventForADate(String idRoom, LocalDate date) {
        List<Event> roomEventsForToday = new ArrayList<>();
        for (VEvent vEvent : calendarManager.getAllEvents()) {
            Event event = vEventToEvent(vEvent);
            if (event.idRoom().equals(idRoom) && event.date().equals(date)) {
                roomEventsForToday.add(event);
            }
        }
        return roomEventsForToday;
    }

    /**
     * This methode is used to get an event for a room for a specific date and start time.
     * @param date the date.
     * @param idRoom the id of the room.
     * @param startTime the start time.
     * @return an event if it exists, otherwise null.
     */
    public Event getEvent(LocalDate date, String idRoom, LocalTime startTime) {
        List<Event> events = loadRoomEventForADate(idRoom, date);
        for (Event event : events) {
            if (event.slot().start().equals(startTime)) {
                return event;
            }
        }
        return null;
    }

    /**
     * This methode is used to load all the events for today.
     * @param today the date of today.
     * @return a list of today's events.
     */
    public List<Event> loadEventsForToday(LocalDate today) {
        List<Event> todayEvents = new ArrayList<>();
        for (VEvent vEvent : calendarManager.getAllEvents()) {
            LocalDate eventDate = calendarManager.dateFormatter(vEvent.getProperty("DTSTART").get().getValue());
            if (eventDate.equals(today)) {
                Event event = vEventToEvent(vEvent);
                todayEvents.add(event);
            }
        }
        return todayEvents;
    }

    /**
     * This methode is used to add an event.
     * @param event the event to add.
     */
    public void addEvent(Event event) {
        if (event != null) {
            calendarManager.loadCalendar();
            calendarManager.getCalendar().add(eventToVEvent(event));
            calendarManager.saveCalendar();
        }
    }

    private VEvent eventToVEvent(Event event) {
        LocalDateTime startDateTime = LocalDateTime.of(event.date(), event.slot().start());
        LocalDateTime endDateTime = LocalDateTime.of(event.date(), event.slot().end());
        VEvent vEvent = new VEvent();
        vEvent.add(createUid(event, vEvent));
        vEvent.add(createDtStart(startDateTime));
        vEvent.add(createDtEnd(endDateTime));
        vEvent.add(createDescription(event.description()));
        vEvent.add(createLocation(event.idRoom()));
        vEvent.add(createOrganizer(event));
        return vEvent;
    }

    private Uid createUid(Event event, VEvent vEvent) {
        String dtstamp = vEvent.getProperty(Property.DTSTAMP)
                .map(Property::getValue)
                .orElse("default_dtstamp");
        return new Uid(dtstamp.trim() + "-" + event.matricule());
    }

    private DtStart<LocalDateTime> createDtStart(LocalDateTime startDateTime) {
        return new DtStart<>(startDateTime);
    }

    private DtEnd<LocalDateTime> createDtEnd(LocalDateTime endDateTime) {
        return new DtEnd<>(endDateTime);
    }

    private Description createDescription(String description) {
        return new Description(description);
    }

    private Location createLocation(String location) {
        return new Location(location);
    }

    private Organizer createOrganizer(Event event) {
        String email = "MAILTO:" + event.email();
        Organizer organizer = new Organizer(email);
        organizer.add(new Cn(event.name()));
        return organizer;
    }

    private Event vEventToEvent(VEvent vEvent) {
        String matricule = extractMatricule(vEvent);
        String idRoom = vEvent.getProperty("location").get().getValue();
        LocalDate date = calendarManager.dateFormatter(vEvent.getProperty("DTSTART").get().getValue());
        Slot slot = extractSlot(vEvent);
        String description = vEvent.getProperty("description").get().getValue();
        String email = vEvent.getProperty("organizer").get().getValue();
        String name = vEvent.getProperty("organizer").get().getParameter("CN").get().getValue();

        return new Event(idRoom, email, name, matricule, date, slot, description);
    }

    private String extractMatricule(VEvent vEvent) {
        return vEvent.getProperty("uid").get().getValue().split("-")[1].trim();
    }

    private Slot extractSlot(VEvent vEvent) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");
        LocalDateTime startDateTime = LocalDateTime.parse(vEvent.getProperty("DTSTART").get().getValue(), formatter);
        LocalDateTime endDateTime = LocalDateTime.parse(vEvent.getProperty("DTEND").get().getValue(), formatter);
        return new Slot(startDateTime.toLocalTime(), endDateTime.toLocalTime());
    }
}
