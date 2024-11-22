package org.helmo.mma.admin.app;

import joptsimple.OptionSet;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.*;
import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.entities.User;
import org.helmo.mma.admin.domains.ports.*;
import org.helmo.mma.admin.domains.services.ReservationService;
import org.helmo.mma.admin.infrastructures.bdstorage.daos.RoomDaoImp;
import org.helmo.mma.admin.infrastructures.bdstorage.daos.ServiceDaoImp;
import org.helmo.mma.admin.infrastructures.bdstorage.factories.StorageFacotry;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;
import org.helmo.mma.admin.infrastructures.filestorage.CalendarRepository;
import org.helmo.mma.admin.infrastructures.filestorage.RoomRepository;
import org.helmo.mma.admin.infrastructures.filestorage.ServiceRepository;
import org.helmo.mma.admin.infrastructures.filestorage.UsersRepository;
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
        }catch (IOException e) {
            LOGGER.error("Erreur lors de l'initialisation de l'application: " + e.getMessage());
        }
        try{
            if (dbOptions != null && dbOptions.has("url") && dbOptions.has("user") && dbOptions.has("pass")) {
                String url = (String) dbOptions.valueOf("url");
                String user = (String) dbOptions.valueOf("user");
                String pass = (String) dbOptions.valueOf("pass");
                String connectionUrl = url + "?user=" + user + "&password=" + pass;
                if (!isValidUrl(connectionUrl) || user == null || pass == null) {
                    System.out.println(" argument requis db manquant ou incorrect");
                    return;
                }
                initializeFromDatabase(url, user, pass);
            }
        } catch (InvalidPathException e) {
            LOGGER.info(" argument requis dir manquant ou incorrect");
        }
    }

    private void initializeFromFile(String directoryPath) throws IOException {
        String calendarFilePath = String.valueOf(Paths.get(directoryPath, "calendar.ics"));
        Path calendarFile = Paths.get(calendarFilePath);

        if (!createCalendarFile(calendarFile, calendarFilePath)) {
            return;
        }

        try {
            UserAndRoomDao<Room> roomsRepo = new RoomRepository(String.valueOf(Paths.get(directoryPath, "rooms.csv")));
            String userFilePath = String.valueOf(Paths.get(directoryPath, "users.csv"));
            UserAndRoomDao<User> userRepo = new UsersRepository(userFilePath);
            ServiceDao serviceDao = new ServiceRepository(Paths.get(directoryPath, "services.csv").toString());
            ICalendarRepository calendarRepo = new CalendarRepository(calendarFilePath, userFilePath);
            initializeApplication(roomsRepo, userRepo, calendarRepo, serviceDao);
        } catch (InvalidPathException e) {
            LOGGER.error("Erreur lors de l'initialisation de l'application: " + e.getMessage());
        }
    }

    private void initializeFromDatabase(String url, String user, String pass) throws InvalidPathException {
        IStorageFactory factory = new StorageFacotry(url, user, pass);
        ISQLStorage storage = factory.createSQLStorage();
        UserAndRoomDao<Room> roomsDao = storage.getRoomDao();
        UserAndRoomDao<User> usersDao = storage.getUserDao();
        ICalendarRepository calendarRepo = new ReservationService(factory);
        ServiceDao serviceDao = storage.getServiceDao();
        initializeApplication(roomsDao, usersDao, calendarRepo, serviceDao);
    }

    private void initializeApplication(UserAndRoomDao<Room> roomsRepo, UserAndRoomDao<User> userRepo, ICalendarRepository calendarRepo, ServiceDao serviceDao) throws InvalidPathException {
        WorkingDaySlot workingDaySlots = new WorkingDaySlot();
        IMyCalendar calendar = new MyCalendar(workingDaySlots, calendarRepo);
        PresenterFormatter formatter = new PresenterFormatter(calendar, roomsRepo);
        IReservationDto mapper = new ReservationMapper(userRepo, roomsRepo);
        ReservationRequest request = new ReservationRequest(calendar, roomsRepo, userRepo, calendarRepo, mapper);
        ProposalGenerator proposalGenerator = new ProposalGenerator(calendar, workingDaySlots, roomsRepo);
        View view = new View();
        IReservationDto eventMapper = new ReservationMapper(userRepo, roomsRepo);
        IPresenterServices services = new PresenterServices(calendar, request, eventMapper, proposalGenerator, serviceDao);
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