package org.helmo.mma.admin.infrastructures.bdstorage.daos;

import org.helmo.mma.admin.domains.entities.Service;
import org.helmo.mma.admin.domains.ports.ServiceDao;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;


class ServiceDaoImpTest {
    private ServiceDao serviceDao;
    private Connection connection;
    private List<Service> services;
    @BeforeEach
    void setUp() throws SQLException, IOException {
        String dbPath = Paths.get("src/test/resources/dbtest").toAbsolutePath().toString();
        String url = "jdbc:derby:" + dbPath + ";create=true";
        connection = DriverManager.getConnection(url);

        // Read the SQL file
        String schemaPath = Paths.get("src/test/resources/schema.sql").toAbsolutePath().toString();
        String sql = "CREATE TABLE services (id INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY, description VARCHAR(255))";
        try(Statement statement = connection.createStatement()){
            statement.execute(sql);
        }catch (SQLException e){
            e.printStackTrace();
        }
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("INSERT INTO services (description) VALUES ('Service 1')");
            stmt.execute("INSERT INTO services (description) VALUES ('Service 2')");
        }catch (SQLException e){
            e.printStackTrace();
        }
        serviceDao = new ServiceDaoImp(connection);
    }

    @AfterEach
    void tearDown() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("DROP TABLE services");
        } finally {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        }
    }

    @Test
    void should_get_services() {
        services = serviceDao.getAllServices();
        assertEquals(2, services.size());
    }

    @Test
    void should_get_service_by_id() {
        Service service = serviceDao.getService(1);
        assertEquals("Service 1", service.description());
    }

    @Test
    void should_return_null_when_service_not_found() {
        Service service = serviceDao.getService(999);
        assertEquals(null, service);
    }
}