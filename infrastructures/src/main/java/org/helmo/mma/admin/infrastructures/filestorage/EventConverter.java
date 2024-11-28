package org.helmo.mma.admin.infrastructures.filestorage;

import net.fortuna.ical4j.model.Property;
import net.fortuna.ical4j.model.component.VEvent;
import net.fortuna.ical4j.model.parameter.Cn;
import net.fortuna.ical4j.model.property.*;
import org.helmo.mma.admin.domains.Slot;
import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.domains.entities.User;
import org.helmo.mma.admin.domains.ports.UserAndRoomDao;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * This class is responsible for converting events.
 */
public class EventConverter {
    private final CalendarManager calendarManager;
    private final UserAndRoomDao<User> userAndRoomDao;

    /**
     * Constructor.
     *
     * @param calendarManager the calendar manager
     * @param userAndRoomDao  the user and room dao
     */
    public EventConverter(CalendarManager calendarManager, UserAndRoomDao<User> userAndRoomDao) {
        this.calendarManager = calendarManager;
        this.userAndRoomDao = userAndRoomDao;
    }

    /**
     * This method converts a reservation to a vEvent.
     *
     * @param reservation the reservation
     * @return the vEvent
     */
    public VEvent reservationToVEvent(Reservation reservation) {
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

    /**
     * This method converts a vEvent to a reservation.
     *
     * @param vEvent the vEvent
     * @return the reservation
     */
    public Reservation vEventToReservation(VEvent vEvent) {
        String matricule = extractMatricule(vEvent);
        String idRoom = vEvent.getProperty("location").get().getValue();
        LocalDate date = calendarManager.dateFormatter(vEvent.getProperty("DTSTART").get().getValue());
        Slot slot = extractSlot(vEvent);
        String description = vEvent.getProperty("description").get().getValue();

        return new Reservation(idRoom, matricule, date, slot, description, 0);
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
