package org.helmo.mma.admin.infrastructures;

import net.fortuna.ical4j.data.CalendarBuilder;
import net.fortuna.ical4j.data.CalendarOutputter;
import net.fortuna.ical4j.data.ParserException;
import net.fortuna.ical4j.model.Calendar;
import net.fortuna.ical4j.model.ParameterList;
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
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.Temporal;
import java.util.ArrayList;
import java.util.List;


/**
 * This class manages all the events
 */
public class CalendarRepository implements ICalendarRepository {
    private static final Logger LOGGER = LogManager.getLogger();
    private final String path;
    private Calendar calendar;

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
    private List<VEvent> getAllEvents(){
        List<VEvent> allEvents = new ArrayList<>();
        try (var input = Files.newInputStream(Path.of(path))) {
            CalendarBuilder builder = getCalendarBuilder();
            calendar = builder.build(input);
            for (Object o : calendar.getComponents()) {
                if (o instanceof VEvent vEvent) {;
                    allEvents.add(vEvent);
                }
            }
        } catch (IOException e) {
            LOGGER.error("Erreur lors de la lecture du fichier : {calendar.ics}", e.getMessage());
        } catch (ParserException e) {
            LOGGER.error("Erreur lors du parsing du fichier iCal : {calendar.ics}", e.getMessage());
        }
        return allEvents;
    }

    private CalendarBuilder getCalendarBuilder() {
        return new CalendarBuilder();
    }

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

    @Override
    public Event getEvent(LocalDate date, String idRoom, Slot slot) {
        List<Event> events = loadRoomEventForADate(idRoom, date);
        for (Event event:events){
            if(event.slot().equals(slot)){
                return event;
            }
        }
        return null;
    }

    public Event vEventToEvent(VEvent vEvent) {
        String mat = vEvent.getProperty("uid").get().getValue();
        String [] values = mat.split("-");
        String matricule = values[1].trim();
        String idRoom = vEvent.getProperty("location").get().getValue();

        String startDateTime = vEvent.getProperty("DTSTART").get().getValue();
        String endDateTime = vEvent.getProperty("DTEND").get().getValue();

        /*System.out.println("Date début : "+beginDateTime);
        String endDateTime = vEvent.getProperty("DTEND").get().getValue();
        LocalDate date = dateFormatter(beginDateTime);
        //LocalDate endDate = dateFormatter(endDateTime);
        LocalTime beginTime = formatedTime(beginDateTime);
        LocalTime enTime = formatedTime(endDateTime);*/
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");

        // Convertir la chaîne en LocalDateTime
        LocalDateTime dateTimeStart = LocalDateTime.parse(startDateTime, formatter);
        LocalDateTime dateTimeEnd = LocalDateTime.parse(endDateTime, formatter);

        // Séparer en LocalDate et LocalTime
        LocalDate date = dateTimeStart.toLocalDate();
        LocalTime startTime = dateTimeStart.toLocalTime();
        LocalTime endTime = dateTimeEnd.toLocalTime();

        String description = vEvent.getProperty("description").get().getValue();
        String summary = vEvent.getProperty("summary").get().getValue();
        Organizer organizer = (Organizer) vEvent.getProperty(Property.ORGANIZER).get();
        String email = organizer.getCalAddress().toString();
        Cn commonName = (Cn) organizer.getParameter("CN").get();
        String name = commonName.getValue();
        return new Event(idRoom, email, name, matricule, date, new Slot(startTime, endTime), description, summary);
    }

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

    @Override
    public void addEvent(Event event) {
        if(event!= null){
            loadCalendar();
            calendar.add(eventToVEvent(event));
            saveCalendar();
        }
    }

    private void loadCalendar(){
        try (var input = Files.newInputStream(Path.of(path))) {
            CalendarBuilder builder = getCalendarBuilder();
            calendar = builder.build(input);
        }catch (IOException | ParserException e){
            LOGGER.error("Erreur lors du chargement du calendrier!", e.getMessage());
        }
    }

    private void saveCalendar() {
        try (var output = Files.newOutputStream(Path.of(path), StandardOpenOption.CREATE)) {
            CalendarOutputter outputter = new CalendarOutputter();
            outputter.output(calendar, output);
        } catch (IOException e) {
            LOGGER.error("Erreur lors de l'écriture dans le fichier : {}", e.getMessage());
        }
    }

    public LocalDate dateFormatter(String dateTime) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");
            return LocalDate.parse(dateTime, formatter);
        } catch (DateTimeParseException e) {
            LOGGER.error("Format de date invalide : {}", dateTime);
            throw new IllegalArgumentException("Format de date incorrect.", e);
        }
    }

    private LocalTime formatedTime(String time) {
        String [] valeurs = time.split("T");
        int hour = Integer.parseInt(valeurs[1].substring(0, 2));
        int mn = Integer.parseInt(valeurs[1].substring(4));
        return LocalTime.of(hour, mn);
    }

    private VEvent eventToVEvent(Event event) {
        LocalDateTime startDateTime = LocalDateTime.of(event.date(), event.slot().start());
        LocalDateTime endDateTime = LocalDateTime.of(event.date(), event.slot().end());
        VEvent vEvent = new VEvent();
        String dtstamp = vEvent.getProperty(Property.DTSTAMP)
                .map(Property::getValue)
                .orElse("default_dtstamp");
        //add properties
        vEvent.add(new Uid(dtstamp.trim()+"-"+ event.matricule()));
        vEvent.add(new DtStart<>(startDateTime) );
        vEvent.add(new DtEnd<>(endDateTime));
        vEvent.add(new Description(event.description()));
        vEvent.add(new Location(event.idRoom()));
        String email = "MAILTO:"+event.email();
        Organizer organizer = new Organizer(email);
        organizer.add(new Cn(event.name()));
        vEvent.add(organizer);
        vEvent.add(new Summary(event.summary()));
        return vEvent;
    }
}
