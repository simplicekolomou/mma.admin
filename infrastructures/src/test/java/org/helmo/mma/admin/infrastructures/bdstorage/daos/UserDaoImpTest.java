package org.helmo.mma.admin.infrastructures.bdstorage.daos;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class UserDaoImpTest {
    private Connection connection;
    private RoomDaoImp roomDaoImp;
    private String url = "jdbc:mysql://192.168.132.200:13306/Q220224";
    private String user = "Q220224";
    private String password = "0224";

    @BeforeEach
    void setUp() throws SQLException {
        connection = DriverManager.getConnection(url, user, password);
        roomDaoImp = new RoomDaoImp(connection);
    }

    @AfterEach
    void tearDown() throws SQLException {
        try{
            if(connection != null && !connection.isClosed()){
                connection.close();
            }
        }catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Test
    void should_initialize_connection() {
        assertNotNull(connection);
    }

    @Test
    void should_initialize_roomDaoImp() {
        assertNotNull(roomDaoImp);
    }

    @Test
    void should_return_all_rooms() {
        assertNotNull(roomDaoImp.getAll());
    }

    @Test
    void should_return_room_by_id() {
        assertNotNull(roomDaoImp.getById("LC1"));
    }

    @Test
    void should_return_null_when_room_not_found() {
        assertNull(roomDaoImp.getById("100"));
    }

    @Test
    void should_return_all_users() {
        assertNotNull(roomDaoImp.getAll());
    }

    @Test
    void should_return_user_by_id() {
        assertNotNull(roomDaoImp.getById("LC1"));
    }

    @Test
    void should_return_null_when_user_not_found() {
        assertNull(roomDaoImp.getById("100"));
    }

    @Test
    void should_return_null_when_user_id_is_null() {
        assertNull(roomDaoImp.getById(null));
    }

    @Test
    void should_return_null_when_user_id_is_empty() {
        assertNull(roomDaoImp.getById(""));
    }

}