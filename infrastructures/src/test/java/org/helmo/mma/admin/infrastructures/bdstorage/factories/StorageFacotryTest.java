package org.helmo.mma.admin.infrastructures.bdstorage.factories;

import org.helmo.mma.admin.domains.exceptions.NoConnexionException;
import org.helmo.mma.admin.domains.ports.IStorageFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.nio.file.Paths;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class StorageFacotryTest {
    private StorageFacotry storageFacotry;
    private String url;
    private String user;
    private String password;
    @BeforeEach
    void setUp() {
        String dbPath = Paths.get("src/test/resources/dbtest").toAbsolutePath().toString();
        url = "jdbc:derby:" + dbPath;
        user = "Q220224";
        password = "0224";
        storageFacotry = new StorageFacotry(url, user, password);
    }

    @Test
    void should_create_SQLStorage_when_connexion_string_is_valid() throws NoConnexionException {
        assertNotNull(storageFacotry.createSQLStorage());
    }

    @Test
    void should_throws_noconnexion_exception_when_url_is_not_valid() throws NoConnexionException {
        IStorageFactory factory = new StorageFacotry(null, null, null);
        assertThrows(NoConnexionException.class, factory::createSQLStorage);
    }

    @Test
    void should_close_connection() throws SQLException, NoConnexionException {
        storageFacotry.createSQLStorage();
        storageFacotry.close();
        assertTrue(storageFacotry.getConnextion().isClosed());
    }
}