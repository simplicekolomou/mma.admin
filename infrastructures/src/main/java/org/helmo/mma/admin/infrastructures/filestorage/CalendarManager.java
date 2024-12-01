package org.helmo.mma.admin.infrastructures.filestorage;

import net.fortuna.ical4j.data.CalendarBuilder;
import net.fortuna.ical4j.data.CalendarOutputter;
import net.fortuna.ical4j.data.ParserException;
import net.fortuna.ical4j.model.Calendar;
import net.fortuna.ical4j.model.component.VEvent;
import net.fortuna.ical4j.model.property.CalScale;
import net.fortuna.ical4j.model.property.ProdId;
import net.fortuna.ical4j.model.property.immutable.ImmutableVersion;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * This class is responsible for managing the calendar.
 */
public class CalendarManager {
    private static final Logger LOGGER = LogManager.getLogger();
    private final String path;
    private Calendar calendar;

    /**
     * Constructor of the class CalendarManager.
     *
     * @param filePath the path of the file.
     * @throws InvalidPathException if the path is invalid.
     */
    public CalendarManager(String filePath) throws InvalidPathException {
        if (filePath != null && !filePath.isEmpty() && !filePath.isBlank()) {
            this.path = filePath;
            initCalendar();
        } else {
            throw new InvalidPathException("argument requis dir manquant ou incorrect");
        }
    }

    private void initCalendar() {
        calendar = new Calendar();
        calendar.add(new ProdId("-//mma//iCal4j 1.0//EN"));
        calendar.add(new ImmutableVersion("2.0"));
        calendar.add(new CalScale(CalScale.VALUE_GREGORIAN));
    }

    /**
     * This methode is used to get all the events from the calendar.
     * @return a list of VEvent.
     */
    public List<VEvent> getAllEvents() {
        List<VEvent> allEvents = new ArrayList<>();
        try {
            if (isFileValid(path)) {
                calendar = buildCalendar(path);
                extractVEvents(calendar, allEvents);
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
            CalendarBuilder builder = new CalendarBuilder();
            return builder.build(input);
        } catch (ParserException e) {
            LOGGER.error("Erreur lors du parsing du fichier iCal : {calendar.ics} " + e.getMessage());
            return null;
        }
    }

    private void extractVEvents(Calendar calendar, List<VEvent> events) {
        if (calendar != null) {
            for (Object o : calendar.getComponents()) {
                if (o instanceof VEvent vEvent) {
                    events.add(vEvent);
                }
            }
        }
    }

    /**
     * This method is used to load the calendar.
     */
    public void loadCalendar() {
        Path filePath = Path.of(path);
        try (var input = Files.newInputStream(filePath)) {
            if(Files.size(filePath) == 0) {
                initCalendar();
                return;
            }
            CalendarBuilder builder = new CalendarBuilder();
            calendar = builder.build(input);
        } catch (IOException | ParserException e) {
            LOGGER.error("Erreur lors du chargement/parsing du fichier : " + e.getMessage());
        }
    }

    /**
     * This method is used to save the calendar.
     */
    public void saveCalendar() {
        try (var output = Files.newOutputStream(Path.of(path), StandardOpenOption.CREATE)) {
            CalendarOutputter outputter = new CalendarOutputter();
            outputter.output(calendar, output);
        } catch (IOException e) {
            LOGGER.error("Erreur lors de l'écriture dans le fichier : " + e.getMessage());
        }
    }

    /**
     * This methode is used to format the date.
     * @param dateTime : the date to be format.
     * @return a LocalDate that represent the date.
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

    /**
     * This method is used to get the calendar.
     * @return the calendar.
     */
    public Calendar getCalendar() {
        return calendar;
    }
}