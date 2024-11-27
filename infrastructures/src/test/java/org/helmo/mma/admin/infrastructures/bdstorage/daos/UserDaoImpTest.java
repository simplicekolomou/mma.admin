package org.helmo.mma.admin.infrastructures.bdstorage.daos;

import org.helmo.mma.admin.domains.entities.User;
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

class UserDaoImpTest {
    private Connection connection;
    private UserAndRoomDao<User> userDao;
    @BeforeEach
    void setUp() throws SQLException {
        String dbPath = Paths.get("src/test/resources/dbtest").toAbsolutePath().toString();
        String url = "jdbc:derby:" + dbPath + ";create=true";
        connection = DriverManager.getConnection(url);

        // Read the SQL file
        String schemaPath = Paths.get("src/test/resources/schema.sql").toAbsolutePath().toString();

        String sql = "CREATE TABLE members (matricule VARCHAR(7) PRIMARY KEY, first_name VARCHAR(100), last_name VARCHAR(60), email VARCHAR(60))";
        try(Statement statement = connection.createStatement()){
            statement.execute(sql);
        }catch (SQLException e){
            e.printStackTrace();
        }

        try(Statement statement = connection.createStatement()) {
            statement.execute("INSERT INTO members (matricule, first_name, last_name, email) VALUES ('A123456', 'Jonh', 'Doe', 'example@gmail.com')");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        userDao = new UserDaoImp(connection);
    }

    @AfterEach
    void tearDown() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("DROP TABLE members");
        } finally {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        }
    }

    @Test
    void should_initialize_userDaoImp() {
        assertNotNull(userDao);
    }

    @Test
    void should_return_all_users() {
        List<User> users = userDao.getAll();
        assertNotNull(users);
        assertEquals(1, users.size());
    }

    @Test
    void should_return_user_by_id() {
        User user = userDao.getById("A123456");
        assertNotNull(user);
        assertEquals("A123456", user.matricule());
    }

    @Test
    void should_return_null_when_user_not_found() {
        User user = userDao.getById("Z123456");
        assertNull(user);
    }

    @Test
    void should_return_null_when_user_id_is_null() {
        assertNull(userDao.getById(null));
    }

    @Test
    void should_return_null_when_user_id_is_empty() {
        assertNull(userDao.getById(""));
    }
}