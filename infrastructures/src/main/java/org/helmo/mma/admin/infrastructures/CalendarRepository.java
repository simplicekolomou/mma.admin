package org.helmo.mma.admin.infrastructures;

import net.fortuna.ical4j.data.CalendarBuilder;
import net.fortuna.ical4j.data.CalendarOutputter;
import net.fortuna.ical4j.data.ParserException;
import net.fortuna.ical4j.model.Calendar;
import net.fortuna.ical4j.model.Component;
import net.fortuna.ical4j.model.Property;
import net.fortuna.ical4j.model.component.VEvent;
import net.fortuna.ical4j.model.property.*;

import java.io.IOException;



import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.Event;
import org.helmo.mma.admin.domains.services.ICalendarRepository;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.Temporal;
import java.util.ArrayList;
import java.util.List;


/**
 * This class manages all the events
 */
public class CalendarRepository implements ICalendarRepository {
    private static final Logger LOGGER = LogManager.getLogger();
    private String path;
    private List<Event> events = new ArrayList<>();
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
        calendar.add(new Version("2.0", "4.0"));
        calendar.add(new CalScale(CalScale.VALUE_GREGORIAN));
    }
    @Override
    public List<Event> loadEventsForToday() {
        List<Event> todayEvents = new ArrayList<>();
        LocalDate today = LocalDate.now();
        findTodayEvents(today, todayEvents);
        return todayEvents;
    }

    private void findTodayEvents(LocalDate today, List<Event> todayEvents) {
        try(var input = Files.newInputStream(Path.of(path))){
            CalendarBuilder builder = new CalendarBuilder();
            Calendar calendar = builder.build(input);
            for (Object o : calendar.getComponents()) {
                if (o instanceof VEvent) {
                    VEvent vEvent = (VEvent) o;
                    String dtstartProperty = vEvent.getProperty("DTSTART").get().getValue();
                    LocalDate date = dateFormatter(dtstartProperty);
                    // Vérification si la date de début correspond à la date cible
                    if (date.equals(today)) {
                        Event event = eventFormater(vEvent);
                        todayEvents.add(event);
                    }
                }
            }
        }catch (IOException e){
            e.printStackTrace();
        } catch (ParserException e) {
            throw new RuntimeException(e);
        }
    }

    private Event eventFormater(VEvent vEvent) {
        String mat = vEvent.getProperty("uid").get().getValue();
        String [] values = mat.split("-");
        String matricule = values[1].trim();
        String idRoom = vEvent.getProperty("location").get().getValue();
        String email = vEvent.getProperty("organizer").get().getValue();
        String beginDateTime = vEvent.getProperty("DTSTART").get().getValue();
        String endDateTime = vEvent.getProperty("DTEND").get().getValue();
        LocalDate beginDate = dateFormatter(beginDateTime);
        LocalDate endDate = dateFormatter(endDateTime);
        LocalTime beginTime = formatedTime(beginDateTime);
        LocalTime enTime = formatedTime(endDateTime);
        String description = vEvent.getProperty("description").get().getValue();
        String summary = vEvent.getProperty("summary").get().getValue();
        Event event = new Event(idRoom, matricule, email, beginDate, endDate, beginTime, enTime, description, summary);
        return event;
    }

    private LocalTime formatedTime(String time) {
        String [] valeurs = time.split("T");
        int hour = Integer.parseInt(valeurs[1].substring(0, 2));
        int mn = Integer.parseInt(valeurs[1].substring(4));
        return LocalTime.of(hour, mn);
    }

    /*private Event eventFormater(Component component){
        Event event = null;
        List<Property> properties = new ArrayList<>(component.getProperties());
        String idRoom = properties.get(7).getValue();
        String matricule = properties.get(7).getValue();
        String email = properties.get(2).getValue();
        //LocalDate beginDate, LocalDate endDate, LocalTime beginTime, LocalTime endTime, String description, String summary
        //LocalDate begin = dateFormatter(properties.indexOf(properties.));
        System.out.println(email);
        return event;
    }*/

    private LocalDate dateFormatter(String date) {
        String [] valeurs = date.split("T");
        int year = Integer.parseInt(valeurs[0].trim().substring(0, 4));
        int month = Integer.parseInt(valeurs[0].trim().substring(4, 6));
        int day = Integer.parseInt(valeurs[0].trim().substring(6, 8));

        LocalDate newDate = LocalDate.of(year, month, day);

        /*int hour = Integer.parseInt(valeurs[1].substring(0, 2));
        int mn = Integer.parseInt(valeurs[1].substring(4));
        LocalTime heure = LocalTime.of(hour, mn);*/
        return newDate;
    }

    @Override
    public void addEvent(Event event) {
        VEvent vEvent = createEvent(event);
        writeEventToCalendar(calendar, vEvent);
    }

    private void writeEventToCalendar(Calendar calendar, VEvent vEvent){
        calendar.add(vEvent);
        try(var ouput = Files.newOutputStream(Path.of(path))){
            CalendarOutputter outputter = new CalendarOutputter();
            outputter.output(calendar, ouput);
        }catch (IOException e){
            e.printStackTrace();
        }
    }

    private VEvent createEvent(Event event) {
        LocalDateTime start = LocalDateTime.of(event.beginDate(), event.beginTime());
        LocalDateTime end = LocalDateTime.of(event.endDate(), event.endTime());
        //Event creation
        VEvent vEvent = new VEvent();
        String dtstamp = vEvent.getProperty(Property.DTSTAMP)
                .map(Property::getValue)
                .orElse("default_dtstamp");
        //add properties
        vEvent.add(new Uid(dtstamp.trim()+"-"+ event.matricule()));
        vEvent.add(new Organizer(event.email()));
        vEvent.add(new DtStart<>(start) );
        vEvent.add(new DtEnd<>(end));
        vEvent.add(new Summary(event.summary()));
        vEvent.add(new Description(event.description()));
        vEvent.add(new Location(event.idRoom()));
        return vEvent;
    }


    @Override
    public List<Event> loadEventForRoomDate(String idRoom, LocalDate date) {
        return null;
    }
}
