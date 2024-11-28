package org.helmo.mma.admin.infrastructures.bdstorage.factories;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.ports.ISQLStorage;
import org.helmo.mma.admin.domains.ports.IStorageFactory;
import org.helmo.mma.admin.infrastructures.bdstorage.storage.SQLStorage;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * This class is a factory for creating a storage
 */
public class StorageFacotry implements IStorageFactory {
    private static final Logger LOGGER = LogManager.getLogger();
    private final String url;
    private final String user;
    private final String password;
    private Connection connection;

    /**
     * Constructor
     * @param url the url of the database
     * @param user the user of the database
     * @param password the password of the database
     */
    public StorageFacotry(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /**
     * This method creates a SQL storage
     * @return the SQL storage
     */
    @Override
    public ISQLStorage createSQLStorage() {
        try {
            connection = DriverManager.getConnection(url, user, password);
            return new SQLStorage(connection);
        } catch (SQLException e) {
            LOGGER.error("Erreur lors de la création de la connexion à la base de données: " + e.getMessage());
            return null;
        }
    }

    /**
     * This method closes the connection
     */
    @Override
    public void close(){
        try {
            connection.close();
        } catch (SQLException e) {
            LOGGER.error("Erreur lors de la fermeture de la connexion à la base de données: " + e.getMessage());
        }
    }

    /**
     * This method gets the connection
     * @return the connection
     */
    public Connection getConnextion() {
        return connection;
    }
}
