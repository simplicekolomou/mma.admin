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
     * This method loads all the T elements in the file.
     * @return : returns a list of T. T will be defined according to the parameter.
     */
    List<T> getAll();

    /**
     * This method retrieves a T element by its id.
     * @param id : the id of the element to be retrieved.
     * @return : returns the T element if it exists, null otherwise.
     */
    T getById(String id);
}
