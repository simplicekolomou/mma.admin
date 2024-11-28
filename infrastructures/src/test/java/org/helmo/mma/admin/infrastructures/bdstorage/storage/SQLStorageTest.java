package org.helmo.mma.admin.infrastructures.bdstorage.storage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

class SQLStorageTest {
    private SQLStorage sqlStorage;
    private Connection connection;

    @BeforeEach
    void setUp() throws SQLException, IOException {
        String dbPath = Paths.get("src/test/resources/dbtest").toAbsolutePath().toString();
        String url = "jdbc:derby:" + dbPath + ";create=true";
        connection = DriverManager.getConnection(url);

        // Read the SQL file
        String schemaPath = Paths.get("src/test/resources/schema.sql").toAbsolutePath().toString();
        String sql = Files.readString(Paths.get(schemaPath));
        sqlStorage = new SQLStorage(connection);
    }
    @Test
    void should_get_user_dao() {
        assertNotNull(sqlStorage.getUserDao());
    }

    @Test
    void should_get_room_dao() {
        assertNotNull(sqlStorage.getRoomDao());
    }

    @Test
    void should_get_reservation_service_dao() {
        assertNotNull(sqlStorage.getReservationServicesDao());
    }

    @Test
    void should_get_reservation_dao() {
        assertNotNull(sqlStorage.getReservationDao());
    }

    @Test
    void should_get_service_dao() {
        assertNotNull(sqlStorage.getServiceDao());
    }

    @Test
    void should_begin_transaction() throws SQLException {
        sqlStorage.beginTransaction();
        assertFalse(connection.getAutoCommit());
    }

    /*@Test
    void should_throw_exception_when_commit_transaction() throws SQLException {
        Connection mockConnection = mock(Connection.class);
        doThrow(new SQLException("Commit failed")).when(mockConnection).commit();
        SQLStorage sqlStorageWithMock = new SQLStorage(mockConnection);

        sqlStorageWithMock.beginTransaction();
        RuntimeException exception = assertThrows(RuntimeException.class, sqlStorageWithMock::commitTransaction);
        assertEquals("Commit failed", exception.getCause().getMessage());
    }*/

    @Test
    void should_commit_transaction() throws SQLException {
        sqlStorage.beginTransaction();
        sqlStorage.commitTransaction();
        assertTrue(connection.getAutoCommit());
    }

    @Test
    void should_rool_back_transaction() throws SQLException {
        sqlStorage.beginTransaction();
        sqlStorage.rollbackTransaction();
        assertTrue(connection.getAutoCommit());
    }
}