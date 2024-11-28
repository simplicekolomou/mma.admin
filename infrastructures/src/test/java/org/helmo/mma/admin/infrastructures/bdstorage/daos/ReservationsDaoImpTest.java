package org.helmo.mma.admin.infrastructures.bdstorage.daos;

import org.helmo.mma.admin.domains.ReservationAndServiceDatas;
import org.helmo.mma.admin.domains.Slot;
import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.domains.exceptions.ResourceNotAvailableException;
import org.helmo.mma.admin.domains.ports.ReservationDao;
import org.helmo.mma.admin.domains.ports.ReservationServicesDao;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReservationsDaoImpTest {
    private Connection connection;
    private ReservationDao reservationDao;
    private ReservationServicesDao reservationServicesDao;
    private Reservation reservation;
    private Connection mockConnection;

    @BeforeEach
    public void setUp() throws SQLException, IOException {
        String dbPath = Paths.get("src/test/resources/dbtest").toAbsolutePath().toString();
        String url = "jdbc:derby:" + dbPath + ";create=true";
        connection = DriverManager.getConnection(url);

        // Read the SQL file
        String schemaPath = Paths.get("src/test/resources/schema.sql").toAbsolutePath().toString();
        String sql = Files.readString(Paths.get(schemaPath));

        try (Statement stmt = connection.createStatement()) {
            // Execute the SQL script
            for (String statement : sql.split(";")) {
                if (!statement.trim().isEmpty()) {
                    try {
                        stmt.execute(statement);
                    } catch (SQLException e) {
                        if (!e.getSQLState().equals("X0Y32")) { // Ignore "Table/View already exists" error
                            throw e;
                        }
                    }
                }
            }
        }
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("INSERT INTO rooms (id_room, name, capacity) VALUES ('R01', 'Salle 1', 10)");
            stmt.execute("INSERT INTO members (matricule, first_name, last_name, email) VALUES ('A123456', 'Jean', 'Dupont', 'example@gmail.com')");
            stmt.execute("INSERT INTO services (description) VALUES ('Service 1')");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        mockConnection = mock(Connection.class);
        reservation = new Reservation("R01", "A123456", LocalDate.of(2024, 11, 03), new Slot(LocalTime.of(10, 0), LocalTime.of(11, 0)), "Réunion", 5);
        reservationServicesDao = new ReservationsServicesDaoImp(connection);
        reservationDao = new ReservationsDaoImp(connection);
    }

    @AfterEach
    public void tearDown() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("DROP TABLE reservations_services");
            stmt.execute("DROP TABLE reservations");
            stmt.execute("DROP TABLE rooms");
            stmt.execute("DROP TABLE members");
            stmt.execute("DROP TABLE services");
        } finally {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        }
    }

    @Test
    public void should_add_reservation_if_it_is_valid() throws SQLException, ResourceNotAvailableException {
        reservationDao.addReservation(reservation);
        try (PreparedStatement statement = connection.prepareStatement("SELECT * FROM reservations WHERE id_room = ?")) {
            statement.setString(1, "R01");
            var resultSet = statement.executeQuery();
            assertTrue(resultSet.next());
            assertEquals("A123456", resultSet.getString("matricule"));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void should_return_last_reservation_id() throws SQLException, ResourceNotAvailableException {
        reservationDao.addReservation(reservation);
        int lastId = reservationDao.getLastReservationId();
        assertEquals(1, lastId);
    }

    @Test
    void should_return_negative_int_when_no_reservation() throws SQLException, ResourceNotAvailableException {
        int lastId = reservationDao.getLastReservationId();
        assertEquals(-1, lastId);
    }

    @Test
    public void should_load_reservation_and_services_of_room_for_a_today() throws SQLException, ResourceNotAvailableException {
        reservationDao.addReservation(reservation);
        int idLastReservation = reservationDao.getLastReservationId();
        reservationServicesDao.createReservationService(new HashMap<>(Map.of(idLastReservation, List.of(1))));
        ReservationAndServiceDatas reservationAndServices = reservationDao.getReservationAndServices(LocalDate.of(2024, 11, 3), "R01", LocalTime.of(10, 0));
        assertNotNull(reservationAndServices);
        assertEquals("A123456", reservationAndServices.reservation().matricule());
        assertEquals(1, reservationAndServices.services().size());
    }

    @Test
    public void should_load_todays_reservations() throws SQLException, ResourceNotAvailableException {
        Reservation reservation1 = new Reservation("R01", "A123456", LocalDate.now(), new Slot(LocalTime.of(10, 0), LocalTime.of(11, 0)), "Réunion", 5);
        reservationDao.addReservation(reservation1);
        List<Reservation> reservations = reservationDao.loadReservationForToday(LocalDate.now());
        assertFalse(reservations.isEmpty());
        assertEquals("A123456", reservations.get(0).matricule());
    }

    @Test
    public void should_load_room_reservation_for_a_date() throws SQLException, ResourceNotAvailableException {
        reservationDao.addReservation(reservation);
        List<Reservation> reservations = reservationDao.loadRoomReservationForADate("R01", LocalDate.parse("2024-11-03"));
        assertFalse(reservations.isEmpty());
        assertEquals("A123456", reservations.get(0).matricule());
    }

    @Test
    public void should_return_null_when_no_reservation_found() throws SQLException, ResourceNotAvailableException {
        ReservationAndServiceDatas reservationAndServices = reservationDao.getReservationAndServices(LocalDate.of(2024, 11, 3), "R01", LocalTime.of(10, 0));
        assertNull(reservationAndServices);
    }

    @Test
    public void should_return_empty_list_when_no_reservations_for_today() throws SQLException, ResourceNotAvailableException {
        List<Reservation> reservations = reservationDao.loadReservationForToday(LocalDate.now());
        assertTrue(reservations.isEmpty());
    }

    @Test
    public void should_return_empty_list_when_no_reservations_for_room_and_date() throws SQLException, ResourceNotAvailableException {
        List<Reservation> reservations = reservationDao.loadRoomReservationForADate("R01", LocalDate.parse("2024-11-03"));
        assertTrue(reservations.isEmpty());
    }

    @Test
    void should_return_negative_int_when_no_reservation_id() throws SQLException {
        String query = "SELECT MAX(id) FROM reservations";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            var method = ReservationsDaoImp.class.getDeclaredMethod("executeLastReservationIdQuery", PreparedStatement.class);
            method.setAccessible(true);
            assertEquals(-1, method.invoke(reservationDao, statement));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    void should_return_negative_int_when_no_reservation_id_2() throws SQLException {
        String query = "SELECT MAX(id) FROM reservations";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            var method = ReservationsDaoImp.class.getDeclaredMethod("executeLastReservationIdQuery", PreparedStatement.class);
            method.setAccessible(true);

            // Mocking ResultSet to simulate no results
            ResultSet mockResultSet = mock(ResultSet.class);
            when(statement.executeQuery()).thenReturn(mockResultSet);
            when(mockResultSet.next()).thenReturn(false);

            assertEquals(-1, method.invoke(reservationDao, statement));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    @Test
    void should_throw_exception_when_loading_reservations_with_sql_error1() throws SQLException {
        reservationDao = new ReservationsDaoImp(mockConnection);
        when(mockConnection.prepareStatement(anyString())).thenThrow(new SQLException("Database error"));

        assertThrows(ResourceNotAvailableException.class, () -> reservationDao.loadRoomReservationForADate("R01", LocalDate.of(2024, 11, 3)));
    }

    @Test
    void should_throw_exception_when_loading_reservations_with_sql_error() throws SQLException {
        String idRoom = "R01";
        LocalDate date = LocalDate.of(2024, 11, 03);
        reservationDao = new ReservationsDaoImp(mockConnection);
        when(mockConnection.prepareStatement(anyString())).thenThrow(new SQLException("Database error"));

        assertThrows(ResourceNotAvailableException.class, () -> reservationDao.loadRoomReservationForADate(idRoom, date));
    }
}