package org.helmo.mma.admin.app;

import joptsimple.OptionSet;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.*;
import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.entities.User;
import org.helmo.mma.admin.domains.exceptions.NoConnexionException;
import org.helmo.mma.admin.domains.ports.*;
import org.helmo.mma.admin.domains.services.ReservationService;
import org.helmo.mma.admin.infrastructures.bdstorage.factories.StorageFacotry;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;
import org.helmo.mma.admin.infrastructures.filestorage.*;
import org.helmo.mma.admin.infrastructures.mapper.ReservationMapper;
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

/**
 * This class is used to launch the application.
 */
public class ApplicationLauncher {
    private static final Logger LOGGER = LogManager.getLogger();

    /**
     * this method initializes all application objects and launches the application
     * @param fileOptions : the options for the file
     * @param dbOptions : the options for the database
     */
    public void launch(OptionSet fileOptions, OptionSet dbOptions) throws  NoConnexionException{
        if (fileOptions != null) {
            handleFileOptions(fileOptions);
        }else if (dbOptions != null) {
            handleDbOptions(dbOptions);
        }
    }

    private void handleFileOptions(OptionSet fileOptions) {
        try {
            if (fileOptions.has("dir")) {
                String directoryPath = (String) fileOptions.valueOf("dir");
                initializeFromFile(directoryPath);
            }
        } catch (IOException e) {
            LOGGER.error("Erreur lors de l'initialisation de l'application: " + e.getMessage());
        }
    }

    private void handleDbOptions(OptionSet dbOptions) throws NoConnexionException {
        if (dbOptions.has("url") && dbOptions.has("user") && dbOptions.has("pass")) {
            String url = (String) dbOptions.valueOf("url");
            String user = (String) dbOptions.valueOf("user");
            String pass = (String) dbOptions.valueOf("pass");
            String connectionUrl = url + "?user=" + user + "&password=" + pass;
            if (isValidDbOptions(connectionUrl, user, pass)) {
                try {
                    initializeFromDatabase(url, user, pass);
                } catch (InvalidPathException e) {
                    LOGGER.info("argument requis dir manquant ou incorrect");
                }
            } else {
                LOGGER.error("argument requis db manquant ou incorrect");
            }
        }
    }

    private boolean isValidDbOptions(String connectionUrl, String user, String pass) {
        return isValidUrl(connectionUrl) && user != null && pass != null;
    }

    private void initializeFromFile(String directoryPath) throws IOException {
        String calendarFilePath = String.valueOf(Paths.get(directoryPath, "calendar.ics"));
        Path calendarFile = Paths.get(calendarFilePath);
        if (!createCalendarFile(calendarFile, calendarFilePath)) {
            return;
        }
        initializeRepositories(directoryPath, calendarFilePath);
    }

    private void initializeRepositories(String directoryPath, String calendarFilePath) {
        try {
            UserAndRoomDao<Room> roomsRepo = new RoomRepository(String.valueOf(Paths.get(directoryPath, "rooms.csv")));
            String userFilePath = String.valueOf(Paths.get(directoryPath, "users.csv"));
            String serviceFilePath = String.valueOf(Paths.get(directoryPath, "services.csv"));
            UserAndRoomDao<User> userRepo = new UsersRepository(userFilePath);
            ServiceDao serviceDao = new ServiceRepository(serviceFilePath);
            UserAndRoomDao<User> userAndRoomDao = new UsersRepository(userFilePath);
            ICalendarRepository calendarRepo = new CalendarRepository(calendarFilePath, userAndRoomDao);
            initializeApplication(roomsRepo, userRepo, calendarRepo, serviceDao);
        } catch (InvalidPathException e) {
            LOGGER.error("Erreur lors de l'initialisation de l'application: " + e.getMessage());
        }
    }

    private void initializeFromDatabase(String url, String user, String pass) throws InvalidPathException, NoConnexionException {
        try(IStorageFactory factory = new StorageFacotry(url, user, pass)){
            ISQLStorage storage = factory.createSQLStorage();
            UserAndRoomDao<Room> roomsDao = storage.getRoomDao();
            UserAndRoomDao<User> usersDao = storage.getUserDao();
            ICalendarRepository calendarRepo = new ReservationService(factory);
            ServiceDao serviceDao = storage.getServiceDao();
            initializeApplication(roomsDao, usersDao, calendarRepo, serviceDao);
        }catch (IOException e){
            LOGGER.error(e.getMessage());
        }
    }

    private void initializeApplication(UserAndRoomDao<Room> roomsRepo, UserAndRoomDao<User> userRepo, ICalendarRepository calendarRepo, ServiceDao serviceDao) throws InvalidPathException {
        WorkingDaySlot workingDaySlots = new WorkingDaySlot();
        IMyCalendar calendar = new MyCalendar(workingDaySlots, calendarRepo);
        PresenterFormatter formatter = new PresenterFormatter(calendar, roomsRepo);
        IReservationDto mapper = new ReservationMapper(userRepo, roomsRepo);
        ReservationValidator request = new ReservationValidator(calendar, roomsRepo, userRepo, calendarRepo);
        ProposalGenerator proposalGenerator = new ProposalGenerator(calendar, workingDaySlots, roomsRepo);
        View view = new View();
        IPresenterServices services = new PresenterServices(calendar, request, mapper, proposalGenerator, serviceDao);
        IPresenter presenter = new Presenter(formatter, view, services);
        presenter.display();
        presenter.menu();
    }

    private boolean createCalendarFile(Path calendarFile, String calendarFilePath) throws IOException {
        if (!Files.exists(calendarFile)) {
            File file = new File(calendarFilePath);
            if (!file.createNewFile()) {
                LOGGER.error("Problème lors de la création du fichier .ics");
                return false;
            }
        }
        return true;
    }

    /**
     * This method launches the application
     * @param validator : the argument validator
     */
    public void launchApplication(ArgumentValidator validator) throws NoConnexionException {
        if (validator.hasValidFileOptions()) {
            launch(validator.getFileOptions(), null);
        } else if (validator.hasValidDbOptions()) {
            launch(null, validator.getDbOptions());
        } else if (!validator.hasValidDbOptions()) {
            LOGGER.info("argument requis dir ou db manquant ou incorrect");
        }
    }

    private boolean isValidUrl(String url) {
        String regEx = "^jdbc:mysql://([\\d]{1,3}\\.){3}[\\d]{1,3}:[\\d]{1,5}/[\\w]+\\?user=[\\w]+&password=[\\w]+$";
        return url != null && !url.isEmpty() && url.matches(regEx);
    }
}