package org.helmo.mma.admin.infrastructures;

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

public class CalendarManager {
    private static final Logger LOGGER = LogManager.getLogger();
    private final String path;
    private Calendar calendar;

    public CalendarManager(String filePath) throws InvalidPathException {
        if (filePath != null && !filePath.isEmpty() && !filePath.isBlank()) {
            this.path = filePath;
            initCalendar();
        } else {
            LOGGER.warn("argument requis dir manquant ou incorrect");
            throw new InvalidPathException("argument requis dir manquant ou incorrect");
        }
    }

    private void initCalendar() {
        calendar = new Calendar();
        calendar.add(new ProdId("-//mma//iCal4j 1.0//EN"));
        calendar.add(new ImmutableVersion("2.0"));
        calendar.add(new CalScale(CalScale.VALUE_GREGORIAN));
    }

    public List<VEvent> getAllEvents() {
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
            CalendarBuilder builder = new CalendarBuilder();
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

    public void loadCalendar() {
        Path filePath = Path.of(path);
        try (var input = Files.newInputStream(filePath)) {
            CalendarBuilder builder = new CalendarBuilder();
            calendar = builder.build(input);
        } catch (IOException | ParserException e) {
            LOGGER.error("Erreur lors du chargement du calendrier!" + e.getMessage());
        }
    }

    public void saveCalendar() {
        try (var output = Files.newOutputStream(Path.of(path), StandardOpenOption.CREATE)) {
            CalendarOutputter outputter = new CalendarOutputter();
            outputter.output(calendar, output);
        } catch (IOException e) {
            LOGGER.error("Erreur lors de l'écriture dans le fichier : " + e.getMessage());
        }
    }

    public LocalDate dateFormatter(String dateTime) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");
            return LocalDate.parse(dateTime, formatter);
        } catch (DateTimeParseException e) {
            LOGGER.error("Format de date invalide : " + e.getMessage());
            throw new IllegalArgumentException("Format de date incorrect.", e);
        }
    }

    public Calendar getCalendar() {
        return calendar;
    }
}