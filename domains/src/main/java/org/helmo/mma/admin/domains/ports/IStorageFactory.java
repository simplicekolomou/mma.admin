package org.helmo.mma.admin.domains.ports;

import org.helmo.mma.admin.domains.exceptions.NoConnexionException;

import java.io.Closeable;
import java.sql.SQLException;

/**
 * This interface is a factory for creating a storage
 */
public interface IStorageFactory extends Closeable {

    /**
     * This method creates a SQL storage
     * @return the SQL storage
     */
    ISQLStorage createSQLStorage() throws NoConnexionException;
}
