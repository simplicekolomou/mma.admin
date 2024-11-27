package org.helmo.mma.admin.infrastructures.bdstorage.daos;

import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.ports.UserAndRoomDao;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RoomDaoImpTest {
    private Connection connection;
    private UserAndRoomDao<Room> roomDao;
    @BeforeEach
    void setUp() throws SQLException {
        String dbPath = Paths.get("src/test/resources/dbtest").toAbsolutePath().toString();
        String url = "jdbc:derby:" + dbPath + ";create=true";
        connection = DriverManager.getConnection(url);

        // Read the SQL file
        String schemaPath = Paths.get("src/test/resources/schema.sql").toAbsolutePath().toString();

        String sql = "CREATE TABLE rooms (id_room VARCHAR(3) PRIMARY KEY, name VARCHAR(100), capacity INT)";
        try(Statement statement = connection.createStatement()){
            statement.execute(sql);
        }catch (SQLException e){
            e.printStackTrace();
        }

        try(Statement statement = connection.createStatement()) {
            statement.execute("INSERT INTO rooms (id_room, name, capacity) VALUES ('LC1', 'Learning center 1', 10)");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        roomDao = new RoomDaoImp(connection);
    }

    @Test
    void should_throw_sqlException_when_query_fails() {
        assertThrows(SQLException.class, () -> {
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("DROP TABLE IF EXISTS rooms");
            }
            roomDao.getById("LC1");
        });
    }
    @AfterEach
    void tearDown() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("DROP TABLE rooms");
        } finally {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        }
    }

    @Test
    void should_initialize_roomDaoImp() {
        assertNotNull(roomDao);
    }

    @Test
    void should_return_all_rooms() {
        List<Room> rooms = roomDao.getAll();
        assertNotNull(rooms);
        assertEquals(1, rooms.size());
    }

    @Test
    void should_return_room_by_id() {
        Room room = roomDao.getById("LC1");
        assertNotNull(room);
        assertEquals("LC1", room.idRoom());
    }

    @Test
    void should_return_null_when_room_not_found() {
        Room room = roomDao.getById("LC2");
        assertNull(room);
    }

    @Test
    void should_return_null_when_room_id_is_null() {
        assertNull(roomDao.getById(null));
    }

    @Test
    void should_return_null_when_room_id_is_empty() {
        assertNull(roomDao.getById(""));
    }
}