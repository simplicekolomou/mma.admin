package org.helmo.mma.admin.domains.ports;

import java.sql.SQLException;
import java.util.List;

/**
 * This interface provides methods for loading elements from a cvs file.
 * The contents of the file must respect the following formatting: column,column,column.
 * @param <T> : The T parameter is defined by the concrete type of the loaded elements.
 */
public interface UserAndRoomDao<T> {
    /**
     * this generic method loads elements from a cvs file.
     * @return : returns the list of loaded items.
     */
    List<T> getAll();
    T getById(String id);
}
