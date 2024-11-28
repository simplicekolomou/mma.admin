package org.helmo.mma.admin.infrastructures.bdstorage.daos;

import org.helmo.mma.admin.domains.Slot;
import org.helmo.mma.admin.domains.entities.Reservation;
import org.helmo.mma.admin.domains.entities.ReservationService;
import org.helmo.mma.admin.domains.entities.Service;
import org.helmo.mma.admin.domains.exceptions.ResourceNotAvailableException;
import org.helmo.mma.admin.domains.ports.ReservationDao;
import org.helmo.mma.admin.domains.ports.ReservationServicesDao;
import org.helmo.mma.admin.domains.ports.ServiceDao;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ReservationsServicesDaoImpTest {
    private Map<Integer, List<Integer>> service;
    private Connection connection;
    private ReservationDao reservationDao;
    private ReservationServicesDao reservationServicesDao;

    @BeforeEach
    void setUp() throws SQLException, IOException {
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
                        // Ignore "Table/View already exists" error
                        if (!e.getSQLState().equals("X0Y32")) {
                            throw e;
                        }
                    }
                }
            }
        }
        try(Statement statement = connection.createStatement()){
            statement.execute("INSERT INTO rooms (id_room, name, capacity) VALUES ('R01', 'Salle 1', 10)");
            statement.execute("INSERT INTO members (matricule, first_name, last_name, email) VALUES ('A123456', 'Jean', 'Dupont', 'example@gmail.com')");
            statement.execute("INSERT INTO reservations (id_room, matricule, date_start, start_time, end_time, description, number_of_people) VALUES ('R01', 'A123456', '2024-11-03', '10:00', '11:00', 'Réunion', 5)");
            statement.execute("INSERT INTO services (description) VALUES ('Service 1')");
            statement.execute("INSERT INTO services (description) VALUES ('Service 2')");
        }catch (SQLException e){
            e.printStackTrace();
        }
        reservationDao = new ReservationsDaoImp(connection);
        service = Map.of(1, List.of(1, 2));
        reservationServicesDao = new ReservationsServicesDaoImp(connection);
    }

    @AfterEach
    void tearDown() throws SQLException {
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
    void should_create_service() throws SQLException, ResourceNotAvailableException {
        reservationServicesDao.createReservationService(service);
        List<ReservationService> reservationServicse = reservationServicesDao.getReservationService();
        assertNotNull(reservationServicse);
        assertEquals(2, reservationServicse.size());
        assertEquals(1, reservationServicse.get(0).idReservation());
    }
}