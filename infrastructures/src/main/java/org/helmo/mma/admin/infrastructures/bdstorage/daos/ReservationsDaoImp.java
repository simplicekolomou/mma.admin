package org.helmo.mma.admin.infrastructures.bdstorage.daos;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.ReservationAndServiceDatas;
import org.helmo.mma.admin.domains.ServiceDatas;
import org.helmo.mma.admin.domains.Slot;
import org.helmo.mma.admin.domains.entities.Reservation;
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

    /**
     * Constructor
     * @param connection the connection to the database
     */
    public ReservationsDaoImp(Connection connection) {
        this.connection = connection;
    }

    /**
     * This method is used to add a reservation
     * @param reservation the reservation to add
     * @throws SQLException if an error occurs
     */
    @Override
    public void addReservation(Reservation reservation) throws SQLException {
        String query = "INSERT INTO reservations (matricule, id_room, date_start, start_time, end_time, description, number_of_people) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            insertReservation(reservation, statement);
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

    /**
     * This methode is used to get the last reservation id
     * @return the last reservation id
     * @throws SQLException if an error occurs
     */
    @Override
    public int getLastReservationId() throws SQLException {
        String query = "SELECT MAX(id) FROM reservations";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            return executeLastReservationIdQuery(statement);
        }
    }

    private int executeLastReservationIdQuery(PreparedStatement statement) throws SQLException {
        try (ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                int lastId = resultSet.getInt(1);
                if (!resultSet.wasNull()) {
                    return lastId;
                }
            }
        }
        return -1;
    }

    /**
     * This method is used to add a service to a reservation and load it
     * @param date the date of the reservation
     * @param idRoom the room id
     * @param starttime the start time of the reservation
     * @return the reservation and services
     * @throws SQLException
     */
    @Override
    public ReservationAndServiceDatas getReservationAndServices(LocalDate date, String idRoom, LocalTime starttime) throws SQLException {
        String query = "SELECT * FROM reservations WHERE date_start = ? AND id_room = ? AND start_time = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            return preparedReservationDatas(date, idRoom, starttime, statement);
        }
    }

    private ReservationAndServiceDatas preparedReservationDatas(LocalDate date, String idRoom, LocalTime starttime, PreparedStatement statement) throws SQLException {
        statement.setDate(1, Date.valueOf(date));
        statement.setString(2, idRoom);
        statement.setTime(3, Time.valueOf(starttime));
        try (ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return createReservationAndServiceDatas(resultSet);
            }
        }
        return null;
    }

    private ReservationAndServiceDatas createReservationAndServiceDatas(ResultSet resultSet) throws SQLException {
        int idReservation = resultSet.getInt("id");
        List<ServiceDatas> services = getReservationService(idReservation);
        Reservation reservation = new Reservation(resultSet.getString("id_room"), resultSet.getString("matricule"),
                resultSet.getDate("date_start").toLocalDate(), new Slot(resultSet.getTime("start_time").toLocalTime(), resultSet.getTime("end_time").toLocalTime()), resultSet.getString("description"), resultSet.getInt("number_of_people"));
        return new ReservationAndServiceDatas(reservation, services);
    }

    private List<ServiceDatas> getReservationService(int reservationId) throws SQLException {
        String query = "SELECT s.description FROM reservations_services rs JOIN services s ON rs.id_service = s.id WHERE rs.id_reservation = ?";
        List<ServiceDatas> services = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, reservationId);
            return executeServiceQuery(statement, services);
        }
    }

    private List<ServiceDatas> executeServiceQuery(PreparedStatement statement, List<ServiceDatas> services) throws SQLException {
        try (ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                services.add(new ServiceDatas(resultSet.getString("description")));
            }
        }
        return services;
    }

    /**
     * Load all reservations for a specific date
     *
     * @param date the date
     * @return a list of reservations
     * @throws SQLException if an error occurs
     */
    @Override
    public List<Reservation> loadReservationForToday(LocalDate date) throws SQLException {
        List<Reservation> reservations = new ArrayList<>();
        String query = "SELECT * FROM reservations WHERE date_start = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setDate(1, Date.valueOf(date));
            return constructReservationsList(reservations, statement);
        }
    }

    private List<Reservation> constructReservationsList(List<Reservation> reservations, PreparedStatement statement) throws SQLException {
        try (ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                reservations.add(new Reservation(resultSet.getString("id_room"), resultSet.getString("matricule"), resultSet.getDate("date_start").toLocalDate(), new Slot(resultSet.getTime("start_time").toLocalTime(), resultSet.getTime("end_time").toLocalTime()), resultSet.getString("description"), resultSet.getInt("number_of_people")));
            }
        }
        return reservations;
    }

    /**
     * Load all reservations for a specific room
     *
     * @param idRoom the room id
     * @return a list of reservations
     * @throws SQLException if an error occurs
     */
    @Override
    public List<Reservation> loadRoomReservationForADate(String idRoom, LocalDate date) throws SQLException {
        List<Reservation> reservations = new ArrayList<>();
        String query = "SELECT * FROM reservations WHERE id_room = ? AND date_start = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, idRoom);
            statement.setDate(2, Date.valueOf(date));
            return constructReservationsList(reservations, statement);
        }
    }
}