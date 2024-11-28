package org.helmo.mma.admin.infrastructures.bdstorage.daos;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.ReservationAndServiceDatas;
import org.helmo.mma.admin.domains.ServiceDatas;
import org.helmo.mma.admin.domains.Slot;
import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.domains.exceptions.ResourceNotAvailableException;
import org.helmo.mma.admin.domains.ports.ReservationDao;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * This class is used to manage the reservations in the database
 */
public class ReservationsDaoImp implements ReservationDao {
    private final Connection connection;
    private static final Logger LOGGER = LogManager.getLogger();

    /**
     * Constructor
     * @param connection the connection to the database
     */
    public ReservationsDaoImp(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void addReservation(Reservation reservation) throws SQLException, ResourceNotAvailableException {
        String query = "INSERT INTO reservations (matricule, id_room, date_start, start_time, end_time, description, number_of_people) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            insertReservation(reservation, statement);
        }catch (SQLException e){
            throw new ResourceNotAvailableException("Erreur lors de l'ajout de la réservation: " + e.getMessage());
        }
    }

    private void insertReservation(Reservation reservation, PreparedStatement statement) throws SQLException {
        preparedDatas(reservation, statement);
        statement.execute();
    }

    private void preparedDatas(Reservation reservation, PreparedStatement statement) throws SQLException {
        statement.setString(1, reservation.matricule());
        statement.setString(2, reservation.idRoom());
        statement.setDate(3, Date.valueOf(reservation.date()));
        statement.setTime(4, Time.valueOf(reservation.slot().start()));
        statement.setTime(5, Time.valueOf(reservation.slot().end()));
        statement.setString(6, reservation.description());
        statement.setInt(7, reservation.nbPersonne());
    }

    @Override
    public int getLastReservationId() throws ResourceNotAvailableException {
        String query = "SELECT MAX(id) FROM reservations";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            return executeLastReservationIdQuery(statement);
        }catch (SQLException e){
            throw new ResourceNotAvailableException("Erreur lors de la récupération de l'id de la réservation: " + e.getMessage());
        }
    }

    private int executeLastReservationIdQuery(PreparedStatement statement) throws ResourceNotAvailableException {
        try (ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                int lastId = resultSet.getInt(1);
                if (!resultSet.wasNull()) {
                    return lastId;
                }
            }
        }catch (SQLException e){
            throw new ResourceNotAvailableException("Erreur lors de la récupération de l'id de la réservation: " + e.getMessage());
        }
        return -1;
    }

    @Override
    public ReservationAndServiceDatas getReservationAndServices(LocalDate date, String idRoom, LocalTime starttime) throws ResourceNotAvailableException {
        String query = "SELECT * FROM reservations WHERE date_start = ? AND id_room = ? AND start_time = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            return preparedReservationDatas(date, idRoom, starttime, statement);
        }catch (SQLException e){
            throw new ResourceNotAvailableException("Erreur lors de la récupération de la réservation et des services: " + e.getMessage());
        }
    }

    private ReservationAndServiceDatas preparedReservationDatas(LocalDate date, String idRoom, LocalTime starttime, PreparedStatement statement) throws ResourceNotAvailableException, SQLException {
        statement.setDate(1, Date.valueOf(date));
        statement.setString(2, idRoom);
        statement.setTime(3, Time.valueOf(starttime));
        try (ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return createReservationAndServiceDatas(resultSet);
            }
        }catch (SQLException e){
            throw new ResourceNotAvailableException("Erreur lors de la récupération de la réservation et des services: " + e.getMessage());
        }
        return null;
    }

    private ReservationAndServiceDatas createReservationAndServiceDatas(ResultSet resultSet) throws SQLException, ResourceNotAvailableException {
        int idReservation = resultSet.getInt("id");
        try{
            List<ServiceDatas> services = getReservationService(idReservation);
            Reservation reservation = new Reservation(resultSet.getString("id_room"), resultSet.getString("matricule"),
                    resultSet.getDate("date_start").toLocalDate(), new Slot(resultSet.getTime("start_time").toLocalTime(), resultSet.getTime("end_time").toLocalTime()), resultSet.getString("description"), resultSet.getInt("number_of_people"));
            return new ReservationAndServiceDatas(reservation, services);
        }catch (ResourceNotAvailableException e) {
            throw new ResourceNotAvailableException(e.getMessage());
        }
    }

    private List<ServiceDatas> getReservationService(int reservationId) throws ResourceNotAvailableException {
        String query = "SELECT s.description FROM reservations_services rs JOIN services s ON rs.id_service = s.id WHERE rs.id_reservation = ?";
        List<ServiceDatas> services = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, reservationId);
            return executeServiceQuery(statement, services);
        }catch (SQLException e){
            throw new ResourceNotAvailableException("Erreur lors de la récupération des services de la réservation: " + e.getMessage());
        }
    }

    private List<ServiceDatas> executeServiceQuery(PreparedStatement statement, List<ServiceDatas> services) throws ResourceNotAvailableException {
        try (ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                services.add(new ServiceDatas(resultSet.getString("description")));
            }
        }catch (SQLException e){
            throw new ResourceNotAvailableException("Erreur lors de l'exécution de la requête: " + e.getMessage());
        }
        return services;
    }

    @Override
    public List<Reservation> loadReservationForToday(LocalDate date) throws ResourceNotAvailableException {
        List<Reservation> reservations = new ArrayList<>();
        String query = "SELECT * FROM reservations WHERE date_start = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setDate(1, Date.valueOf(date));
            return constructReservationsList(reservations, statement);
        }catch (SQLException e){
            throw new ResourceNotAvailableException("Erreur lors de la récupération des réservations: " + e.getMessage());
        }
    }

    private List<Reservation> constructReservationsList(List<Reservation> reservations, PreparedStatement statement) throws ResourceNotAvailableException {
        try (ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                reservations.add(new Reservation(resultSet.getString("id_room"), resultSet.getString("matricule"), resultSet.getDate("date_start").toLocalDate(), new Slot(resultSet.getTime("start_time").toLocalTime(), resultSet.getTime("end_time").toLocalTime()), resultSet.getString("description"), resultSet.getInt("number_of_people")));
            }
        }catch (SQLException e){
            throw new ResourceNotAvailableException("Erreur lors de la récupération des réservations: " + e.getMessage());
        }
        return reservations;
    }

    @Override
    public List<Reservation> loadRoomReservationForADate(String idRoom, LocalDate date) throws SQLException, ResourceNotAvailableException {
        List<Reservation> reservations = new ArrayList<>();
        String query = "SELECT * FROM reservations WHERE id_room = ? AND date_start = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, idRoom);
            statement.setDate(2, Date.valueOf(date));
            return constructReservationsList(reservations, statement);
        }catch (SQLException e){
            throw new ResourceNotAvailableException("Erreur lors de la récupération des réservations: " + e.getMessage());
        }
    }
}