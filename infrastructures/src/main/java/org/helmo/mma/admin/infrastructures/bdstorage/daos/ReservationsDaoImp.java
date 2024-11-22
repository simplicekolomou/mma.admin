package org.helmo.mma.admin.infrastructures.bdstorage.daos;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.Slot;
import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.domains.ports.ReservationDao;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ReservationsDaoImp implements ReservationDao {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Connection connection;
    public ReservationsDaoImp(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void addReservation(Reservation reservation) {
        String query = "INSERT INTO reservations (id_member, id_room, date_start, start_time, end_time, description, number_of_people) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try(PreparedStatement statement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)){
            insertReservation(reservation, statement);
        }catch (SQLException e){
            LOGGER.error("Impossible de se connecter à la base de données."+e.getMessage());
        }
    }

    private void insertReservation(Reservation reservation, PreparedStatement statement) {
        try{
            preparedDatas(reservation, statement);
            statement.execute();
        }catch (SQLException e){
            LOGGER.error("Impossible de créer la réservation." +e.getMessage());
        }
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
    public int getLastReservationId(){
        String query = "SELECT MAX(id) FROM reservations";
        try(PreparedStatement statement = connection.prepareStatement(query)){
            try(ResultSet resultSet = statement.executeQuery()){
                if(resultSet.next()){
                    return resultSet.getInt(1);
                }
            }catch (SQLException e){
                LOGGER.error("Impossible de récupérer le dernier id."+e.getMessage());
            }
        }catch (SQLException e){
            LOGGER.error("Impossible de se connecter à la base de données."+e.getMessage());
        }
        return -1;
    }

    @Override
    public Reservation getReservation(LocalDate date, String idRoom, LocalTime starttime) {
        String query = "SELECT * FROM reservations WHERE date_start = ? AND id_room = ? AND start_time = ?";
        try(PreparedStatement statement = connection.prepareStatement(query)){
            Reservation resultSet = preparedReservationDatas(date, idRoom, starttime, statement);
            if (resultSet != null){
                return resultSet;
            }
        }catch (SQLException e){
            LOGGER.error("Impossible de se connecter à la base de données."+e.getMessage());
        }
        return null;
    }

    private Reservation preparedReservationDatas(LocalDate date, String idRoom, LocalTime starttime, PreparedStatement statement) throws SQLException {
        statement.setDate(1, Date.valueOf(date));
        statement.setString(2, idRoom);
        statement.setTime(3, Time.valueOf(starttime));
        try(ResultSet resultSet = statement.executeQuery()){
            if(resultSet.next()){
                return new Reservation(resultSet.getString("id_room"), resultSet.getString("id_member"), resultSet.getDate("date_start").toLocalDate(), new Slot(resultSet.getTime("start_time").toLocalTime(), resultSet.getTime("end_time").toLocalTime()), resultSet.getString("description"), resultSet.getInt("number_of_people"));
            }else{
                LOGGER.info("Aucune réservation trouvée.");
            }
        }catch (SQLException e){
            LOGGER.error("Impossible de récupérer la réservation."+e.getMessage());
        }
        return null;
    }

    @Override
    public List<Reservation> loadReservationForToday(LocalDate date) {
        List<Reservation> reservations = new ArrayList<>();
        String query = "SELECT * FROM reservations WHERE date_start = ?";
        try(PreparedStatement statement = connection.prepareStatement(query)){
            statement.setDate(1, Date.valueOf(date));
            try(ResultSet resultSet = statement.executeQuery()){
                while(resultSet.next()){
                    reservations.add(new Reservation(resultSet.getString("id_room"), resultSet.getString("id_member"), resultSet.getDate("date_start").toLocalDate(), new Slot(resultSet.getTime("start_time").toLocalTime(), resultSet.getTime("end_time").toLocalTime()), resultSet.getString("description"), resultSet.getInt("number_of_people")));
                }
            }catch (SQLException e){
                LOGGER.error("Impossible de récupérer les réservations."+e.getMessage());
            }
        }catch (SQLException e){
            LOGGER.error("Impossible de se connecter à la base de données."+e.getMessage());
        }
        return reservations;
    }

    @Override
    public List<Reservation> loadRoomReservationForADate(String idRoom, LocalDate date) {
        List<Reservation> reservations = new ArrayList<>();
        String query = "SELECT * FROM reservations WHERE id_room = ? AND date_start = ?";
        try(PreparedStatement statement = connection.prepareStatement(query)){
            statement.setString(1, idRoom);
            statement.setDate(2, Date.valueOf(date));
            try(ResultSet resultSet = statement.executeQuery()){
                while(resultSet.next()){
                    reservations.add(new Reservation(resultSet.getString("id_room"), resultSet.getString("id_member"), resultSet.getDate("date_start").toLocalDate(), new Slot(resultSet.getTime("start_time").toLocalTime(), resultSet.getTime("end_time").toLocalTime()), resultSet.getString("description"), resultSet.getInt("number_of_people")));
                }
            }catch (SQLException e){
                LOGGER.error("Impossible de récupérer les réservations."+e.getMessage());
            }
        }catch (SQLException e){
            LOGGER.error("Impossible de se connecter à la base de données."+e.getMessage());
        }
        return reservations;
    }
}
