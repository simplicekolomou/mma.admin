package org.helmo.mma.admin.infrastructures;

import net.fortuna.ical4j.data.CalendarBuilder;
import net.fortuna.ical4j.data.CalendarOutputter;
import net.fortuna.ical4j.data.ParserException;
import net.fortuna.ical4j.model.Calendar;
import net.fortuna.ical4j.model.Property;
import net.fortuna.ical4j.model.component.VEvent;
import net.fortuna.ical4j.model.parameter.Cn;
import net.fortuna.ical4j.model.property.*;

import java.io.IOException;

import net.fortuna.ical4j.model.property.immutable.ImmutableVersion;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.Slot;
import org.helmo.mma.admin.domains.entities.Event;
import org.helmo.mma.admin.domains.services.ICalendarRepository;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;


import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;


/**
 * This class manages all the events
 */
public class CalendarRepository implements ICalendarRepository {
    private static final Logger LOGGER = LogManager.getLogger();
    private final String path;
    private Calendar calendar;

    /**
     * Constructor
     * @param filePath : the file path
     * @throws InvalidPathException : can launch a InvalidPathException
     * if the file path is incorrect
     */
    public CalendarRepository(String filePath) throws InvalidPathException {
        if (filePath != null && !filePath.isEmpty() && !filePath.isBlank()){
            this.path = filePath;
            initCalendar();
        }else {
            LOGGER.warn("argument requis dir manquant ou incorrect");
            throw new InvalidPathException("argument requis dir manquant ou incorrect");
        }
    }

    private void initCalendar(){
        calendar = new Calendar();
        calendar.add(new ProdId("-//mma//iCal4j 1.0//EN"));
        calendar.add(new ImmutableVersion("2.0"));
        calendar.add(new CalScale(CalScale.VALUE_GREGORIAN));
    }
    private List<VEvent> getAllEvents() {
        List<VEvent> allEvents = new ArrayList<>();
        try {
            if (isFileValid(path)) {
                calendar = buildCalendar(path);
                allEvents = extractVEvents(calendar);
            }
        } catch (IOException e) {
            LOGGER.error("Erreur lors de la vérification ou du chargement du fichier : " + e.getMessage());
        }
        return allEvents;
    }

    private boolean isFileValid(String path) throws IOException {
        Path filePath = Paths.get(path);
        return Files.exists(filePath) && Files.size(filePath) > 0;
    }

    private Calendar buildCalendar(String path) throws IOException {
        try (var input = Files.newInputStream(Paths.get(path))) {
            CalendarBuilder builder = getCalendarBuilder();
            return builder.build(input);
        } catch (ParserException e) {
            LOGGER.error("Erreur lors du parsing du fichier iCal : {calendar.ics} " + e.getMessage());
            return null;
        }
    }

    private List<VEvent> extractVEvents(Calendar calendar) {
        List<VEvent> events = new ArrayList<>();
        if (calendar != null) {
            for (Object o : calendar.getComponents()) {
                if (o instanceof VEvent vEvent) {
                    events.add(vEvent);
                }
            }
        }
        return events;
    }

    private CalendarBuilder getCalendarBuilder() {
        return new CalendarBuilder();
    }

    /**
     * This method loads a room's events at a given date
     * @param idRoom : the id of the room where the events are held.
     * @param date : the date for which the events are loaded.
     * @return : returns events from this date and for this room.
     */
    @Override
    public List<Event> loadRoomEventForADate(String idRoom, LocalDate date) {
        List<Event> roomEventsForToday = new ArrayList<>();
        for(VEvent vEvent: getAllEvents()){
            Event event = vEventToEvent(vEvent);
            if(event.idRoom().equals(idRoom) && event.date().equals(date)){
                roomEventsForToday.add(event);
            }
        }
        return roomEventsForToday;
    }

    /**
     * This method searches for an event
     * @param date : the event's date
     * @param idRoom : the event's room
     * @param slot : the event's slot
     * @return : return returns the event whose idRoom, date and slot
     * correspond respectively to the method parameters.
     */
    @Override
    public Event getEvent(LocalDate date, String idRoom, Slot slot) {
        List<Event> events = loadRoomEventForADate(idRoom, date);
        for (Event event:events){
            if(event.slot().start().equals(slot.start()) && event.slot().end().equals(slot.end())){
                return event;
            }
        }
        return null;
    }

    /**
     * This method convert the VEvent to Event
     * @param vEvent : the VEvent to convert
     * @return : return an Event
     */
    public Event vEventToEvent(VEvent vEvent) {
        String matricule = extractMatricule(vEvent);
        String idRoom = getPropertyValue(vEvent, "location");
        LocalDate date = extractDate(vEvent);
        Slot slot = extractSlot(vEvent);
        String description = getPropertyValue(vEvent, "description");
        String summary = getPropertyValue(vEvent, "summary");
        Organizer organizer = (Organizer) vEvent.getProperty(Property.ORGANIZER).get();
        String email = organizer.getCalAddress().toString();
        String name = extractOrganizerName(organizer);

        return new Event(idRoom, email, name, matricule, date, slot, description, summary);
    }

    private String extractMatricule(VEvent vEvent) {
        String mat = getPropertyValue(vEvent, "uid");
        return mat.split("-")[1].trim();
    }

    private String getPropertyValue(VEvent vEvent, String propertyName) {
        return vEvent.getProperty(propertyName).get().getValue();
    }

    private LocalDate extractDate(VEvent vEvent) {
        String startDateTime = getPropertyValue(vEvent, "DTSTART");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");
        LocalDateTime dateTimeStart = LocalDateTime.parse(startDateTime, formatter);
        return dateTimeStart.toLocalDate();
    }

    private Slot extractSlot(VEvent vEvent) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");
        LocalDateTime startDateTime = LocalDateTime.parse(getPropertyValue(vEvent, "DTSTART"), formatter);
        LocalDateTime endDateTime = LocalDateTime.parse(getPropertyValue(vEvent, "DTEND"), formatter);
        return new Slot(startDateTime.toLocalTime(), endDateTime.toLocalTime());
    }

    private String extractOrganizerName(Organizer organizer) {
        Cn commonName = (Cn) organizer.getParameter("CN").get();
        return commonName.getValue();
    }

    /**
     * This method loads all today's events
     * @param today : today's date
     * @return : returns the list of events for that date.
     */
    @Override
    public List<Event> loadEventsForToday(LocalDate today) {
        List<Event> todayEvents = new ArrayList<>();
        for (Object o : getAllEvents()) {
            if (o instanceof VEvent vEvent) {
                Property dtStartProperty = vEvent.getProperty(Property.DTSTART).get();
                LocalDate date = dateFormatter(dtStartProperty.getValue());
                if (date.equals(today)) {
                    Event event = vEventToEvent(vEvent);
                    todayEvents.add(event);
                }
            }
        }
        return todayEvents;
    }

    /**
     * This method adds an event to file
     * @param event : the event to be added
     */
    @Override
    public void addEvent(Event event) {
        if(event!= null){
            loadCalendar();
            calendar.add(eventToVEvent(event));
            saveCalendar();
        }
    }

    private void loadCalendar() {
        Path filePath = Path.of(path);
        try (var input = Files.newInputStream(filePath)) {
            CalendarBuilder builder = getCalendarBuilder();
            calendar = builder.build(input);
        }catch (IOException | ParserException e){
            LOGGER.error("Erreur lors du chargement du calendrier!" + e.getMessage());
        }
    }

    private void saveCalendar() {
        try (var output = Files.newOutputStream(Path.of(path), StandardOpenOption.CREATE)) {
            CalendarOutputter outputter = new CalendarOutputter();
            outputter.output(calendar, output);
        } catch (IOException e) {
            LOGGER.error("Erreur lors de l'écriture dans le fichier : " + e.getMessage());
        }
    }

    /**
     * this method formats the date (YYYY-mm-dd)
     * @param dateTime : the date time to be format
     * @return : returns a LocalDate representing the formatted date
     */
    public LocalDate dateFormatter(String dateTime) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");
            return LocalDate.parse(dateTime, formatter);
        } catch (DateTimeParseException e) {
            LOGGER.error("Format de date invalide : " + e.getMessage());
            throw new IllegalArgumentException("Format de date incorrect.", e);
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
        vEvent.add(createSummary(event.summary()));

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

    private Summary createSummary(String summary) {
        return new Summary(summary);
    }
}
