package org.helmo.mma.admin.app;

import joptsimple.OptionSet;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.*;
import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.entities.User;
import org.helmo.mma.admin.domains.services.ICSVRepository;
import org.helmo.mma.admin.domains.services.ICalendarRepository;
import org.helmo.mma.admin.domains.services.IEventDTO;
import org.helmo.mma.admin.domains.services.IMyCalendar;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;
import org.helmo.mma.admin.infrastructures.filestorage.CalendarRepository;
import org.helmo.mma.admin.infrastructures.filestorage.RoomRepository;
import org.helmo.mma.admin.infrastructures.filestorage.UsersRepository;
import org.helmo.mma.admin.infrastructures.mapper.EventMapper;
import org.helmo.mma.admin.presentations.IPresenterServices;
import org.helmo.mma.admin.presentations.Presenter;
import org.helmo.mma.admin.presentations.PresenterFormatter;
import org.helmo.mma.admin.presentations.PresenterServices;
import org.helmo.mma.admin.views.View;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ApplicationLauncher {
    private static final Logger LOGGER = LogManager.getLogger();
    public void launch(OptionSet fileOptions, OptionSet dbOptions) {
        try {
            if (fileOptions != null && fileOptions.has("dir")) {
                String directoryPath = (String) fileOptions.valueOf("dir");
                if (!Files.exists(Paths.get(directoryPath))) {
                    System.out.println("Le répertoire spécifié est incorrect");
                    return;
                }
                initializeFromFile(directoryPath);
            }

            if (dbOptions != null && dbOptions.has("url") && dbOptions.has("user") && dbOptions.has("pass")) {
                String connectionUrl = dbOptions.valueOf("url") + "?user=" + dbOptions.valueOf("user") + "&password=" + dbOptions.valueOf("pass");
                if (!isValidUrl(connectionUrl)) {
                    System.out.println("L'URL de connexion est incorrecte");
                    return;
                }
                initializeFromDatabase(connectionUrl);
            }
        } catch (IOException e) {
            LOGGER.error("Erreur lors de l'initialisation de l'application: " + e.getMessage());
        }
    }

    private void initializeFromFile(String directoryPath) throws IOException {
        String calendarFilePath = String.valueOf(Paths.get(directoryPath, "calendar.ics"));
        Path calendarFile = Paths.get(calendarFilePath);

        if (!createCalendarFile(calendarFile, calendarFilePath)) {
            return;
        }

        try{
            ICSVRepository<Room> roomsRepo = new RoomRepository(String.valueOf(Paths.get(directoryPath, "rooms.csv")));
            ICSVRepository<User> userRepo = new UsersRepository(String.valueOf(Paths.get(directoryPath, "users.csv")));
            ICalendarRepository calendarRepo = new CalendarRepository(calendarFilePath);
            initializeApplication(roomsRepo, userRepo, calendarRepo);
        }catch (InvalidPathException e){
            LOGGER.error("Erreur lors de l'initialisation de l'application: " + e.getMessage());
        }
    }


    private void initializeFromDatabase(String connectionUrl) {
        // Implement database connection and initialization logic here
        System.out.println("Connexion à la base de données avec l'URL: " + connectionUrl);
        // Initialize application with database repositories
    }

    private void initializeApplication(ICSVRepository<Room> roomsRepo, ICSVRepository<User> userRepo, ICalendarRepository calendarRepo) {
        AllRooms rooms = new AllRooms(roomsRepo);
        AllUsers users = new AllUsers(userRepo);
        WorkingDaySlot workingDaySlots = new WorkingDaySlot();
        IMyCalendar calendar = new MyCalendar(workingDaySlots, calendarRepo);
        PresenterFormatter formatter = new PresenterFormatter(calendar, rooms);
        IEventDTO mapper = new EventMapper(users, rooms);
        ReservationRequest request = new ReservationRequest(calendar, rooms, users, calendarRepo, mapper);
        ProposalGenerator proposalGenerator = new ProposalGenerator(calendar, rooms, workingDaySlots);
        View view = new View();
        IEventDTO eventMapper = new EventMapper(users, rooms);
        IPresenterServices services = new PresenterServices(calendar, request, eventMapper, proposalGenerator);
        Presenter presenter = new Presenter(formatter, view, services);
        presenter.display();
        presenter.menu();
    }

    private boolean createCalendarFile(Path calendarFile, String calendarFilePath) throws IOException {
        if (!Files.exists(calendarFile)) {
            File file = new File(calendarFilePath);
            if (!file.createNewFile()) {
                LOGGER.error("Problème lors de la création du fichier .ics");
                System.out.println("Problème lors de la création du fichier .ics");
                return false;
            }
        }
        System.out.println("Fichier .ics créé avec succès");
        return true;
    }

    private boolean isValidUrl(String url) {
        String URL_REGEX = "^jdbc:mysql://([\\d]{1,3}\\.){3}[\\d]{1,3}:[\\d]{1,5}/[\\w]+\\?user=[\\w]+&password=[\\w]+$";
        return url != null && !url.isEmpty() && url.matches(URL_REGEX);
    }
}
