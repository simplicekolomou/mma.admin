package org.helmo.mma.admin.infrastructures.bdstorage.factories;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.ports.ISQLStorage;
import org.helmo.mma.admin.domains.ports.IStorageFactory;
import org.helmo.mma.admin.infrastructures.bdstorage.storage.SQLStorage;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class StorageFacotry implements IStorageFactory {
    private static final Logger LOGGER = LogManager.getLogger();
    private final String url;
    private final String user;
    private final String password;

    public StorageFacotry(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }
    @Override
    public ISQLStorage createSQLStorage() {
        try{
            Connection connection = DriverManager.getConnection(url, user, password);
            return new SQLStorage(connection);
        }catch (SQLException e){
            LOGGER.error(e.getMessage());
            throw new RuntimeException("Imposible de créer le storage ", e);
        }
    }
}
