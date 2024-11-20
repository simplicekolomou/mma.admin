package org.helmo.mma.admin.infrastructures.bdStorage.daos;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.Reservation;
import org.helmo.mma.admin.domains.Slot;
import org.helmo.mma.admin.domains.interfacesDao.ReservationsDao;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ReservationsDaoImp implements ReservationsDao {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Connection connection;
    public ReservationsDaoImp(Connection connection) {
        this.connection = connection;
    }
    @Override
    public void createReservation(Reservation reservation) {
        String query = "INSERT INTO reservations (id_member, id_room, id_service, date_start, start_time, end_time, description, nb_personne) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try(PreparedStatement statement = connection.prepareStatement(query)){
            try{
                statement.setString(1, reservation.matricule());
                statement.setString(2, reservation.idRoom());
                statement.setInt(3, reservation.idService());
                statement.setDate(4, Date.valueOf(reservation.date()));
                statement.setTime(5, Time.valueOf(reservation.slot().start()));
                statement.setTime(6, Time.valueOf(reservation.slot().end()));
                statement.setString(7, reservation.description());
                statement.setInt(8, reservation.nbPersonne());
                statement.execute();
            }catch (SQLException e){
                LOGGER.error("Impossible de créer la réservation." +e.getMessage());
            }
        }catch (SQLException e){
            LOGGER.error("Impossible de se connecter à la base de données."+e.getMessage());
        }
    }

    @Override
    public Reservation getReservation(LocalDate date, String idRoom, LocalTime starttime, LocalTime endtime) {
        String query = "SELECT * FROM reservations WHERE date_start = ? AND id_room = ? AND start_time = ? AND end_time = ?";
        try(PreparedStatement statement = connection.prepareStatement(query)){
            statement.setDate(1, Date.valueOf(date));
            statement.setString(2, idRoom);
            statement.setTime(3, Time.valueOf(starttime));
            try(ResultSet resultSet = statement.executeQuery()){
                if(resultSet.next()){
                    return new Reservation(resultSet.getString("id_room"), resultSet.getString("id_member"), resultSet.getDate("date_start").toLocalDate(), new Slot(resultSet.getTime("start_time").toLocalTime(), resultSet.getTime("end_time").toLocalTime()), resultSet.getString("description"), resultSet.getInt("nb_personne"), resultSet.getInt("id_service"));
                }else{
                    LOGGER.info("Aucune réservation trouvée.");
                }
            }catch (SQLException e){
                LOGGER.error("Impossible de récupérer la réservation."+e.getMessage());
            }
        }catch (SQLException e){
            LOGGER.error("Impossible de se connecter à la base de données."+e.getMessage());
        }
        return null;
    }

    @Override
    public List<Reservation> getAllReservations() {
        List<Reservation> reservations = new ArrayList<>();
        String query = "SELECT * FROM reservations";
        try(PreparedStatement statement = connection.prepareStatement(query)){
            try(ResultSet resultSet = statement.executeQuery()){
                while(resultSet.next()){
                    reservations.add(new Reservation(resultSet.getString("id_room"), resultSet.getString("id_member"), resultSet.getDate("date_start").toLocalDate(), new Slot(resultSet.getTime("start_time").toLocalTime(), resultSet.getTime("end_time").toLocalTime()), resultSet.getString("description"), resultSet.getInt("nb_personne"), resultSet.getInt("id_service")));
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
