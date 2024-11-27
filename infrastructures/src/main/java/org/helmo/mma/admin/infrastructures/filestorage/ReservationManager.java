package org.helmo.mma.admin.infrastructures.filestorage;

import net.fortuna.ical4j.model.Property;
import net.fortuna.ical4j.model.component.VEvent;
import net.fortuna.ical4j.model.parameter.Cn;
import net.fortuna.ical4j.model.property.*;
import org.helmo.mma.admin.domains.ReservationAndServiceDatas;
import org.helmo.mma.admin.domains.Slot;
import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.domains.entities.User;
import org.helmo.mma.admin.domains.ports.UserAndRoomDao;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * This class is responsible for managing the events.
 */
public class ReservationManager {
    private final CalendarManager calendarManager;
    private final UserAndRoomDao<User> userAndRoomDao;
    /**
     * Constructor of the class EventManager.
     * @param calendarFile the path of the file.
     * @throws InvalidPathException if the path is invalid.
     */
    public ReservationManager(String calendarFile, UserAndRoomDao<User> userAndRoomDao) throws InvalidPathException {
        this.calendarManager = new CalendarManager(calendarFile);
        this.userAndRoomDao = userAndRoomDao;
    }

    /**
     * This methode is used to load all the events for a room for a specific date.
     * @param idRoom the id of the room.
     * @param date the date.
     * @return a list of events.
     */
    public List<Reservation> loadRoomEventForADate(String idRoom, LocalDate date) {
        List<Reservation> roomEventsForToday = new ArrayList<>();
        for (VEvent vEvent : calendarManager.getAllEvents()) {
            Reservation event = vEventToReservation(vEvent);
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
    public ReservationAndServiceDatas getReservation(LocalDate date, String idRoom, LocalTime startTime) {
        List<Reservation> reservations = loadRoomEventForADate(idRoom, date);
        for (Reservation reservation : reservations) {
            if (reservation.slot().start().equals(startTime)) {

                return new ReservationAndServiceDatas(reservation, new ArrayList<>());
            }
        }
        return null;
    }

    /**
     * This methode is used to load all the events for today.
     * @param today the date of today.
     * @return a list of today's events.
     */
    public List<Reservation> loadReservationsForToday(LocalDate today) {
        List<Reservation> todayReservations = new ArrayList<>();
        for (VEvent vEvent : calendarManager.getAllEvents()) {
            LocalDate eventDate = calendarManager.dateFormatter(vEvent.getProperty("DTSTART").get().getValue());
            if (eventDate.equals(today)) {
                Reservation event = vEventToReservation(vEvent);
                todayReservations.add(event);
            }
        }
        return todayReservations;
    }

    /**
     * This methode is used to add an reservation.
     * @param reservation the reservation to add.
     */
    public void addReservation(Reservation reservation) {
        if (reservation != null) {
            calendarManager.loadCalendar();
            calendarManager.getCalendar().add(reservationToVEvent(reservation));
            calendarManager.saveCalendar();
        }
    }

    private VEvent reservationToVEvent(Reservation reservation) {
        LocalDateTime startDateTime = LocalDateTime.of(reservation.date(), reservation.slot().start());
        LocalDateTime endDateTime = LocalDateTime.of(reservation.date(), reservation.slot().end());
        VEvent vEvent = new VEvent();
        vEvent.add(createUid(reservation, vEvent));
        vEvent.add(createDtStart(startDateTime));
        vEvent.add(createDtEnd(endDateTime));
        vEvent.add(createDescription(reservation.description()));
        vEvent.add(createLocation(reservation.idRoom()));
        vEvent.add(createOrganizer(reservation));
        return vEvent;
    }

    private Uid createUid(Reservation event, VEvent vEvent) {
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

    private Organizer createOrganizer(Reservation reservation) {
        User user = userAndRoomDao.getById(reservation.matricule());
        String email = "MAILTO:" + user.email();
        Organizer organizer = new Organizer(email);
        organizer.add(new Cn(user.name()));
        return organizer;
    }

    private Reservation vEventToReservation(VEvent vEvent) {
        String matricule = extractMatricule(vEvent);
        String idRoom = vEvent.getProperty("location").get().getValue();
        LocalDate date = calendarManager.dateFormatter(vEvent.getProperty("DTSTART").get().getValue());
        Slot slot = extractSlot(vEvent);
        String description = vEvent.getProperty("description").get().getValue();

        return new Reservation(idRoom, matricule, date, slot, description, 0);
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

    /**
     * This methode is used to add services to a reservation.
     * @param reservation the reservation.
     * @param selectedServices the selected services.
     */
    public void addServices(Reservation reservation, Set<Integer> selectedServices) {
        // TODO
    }
}
