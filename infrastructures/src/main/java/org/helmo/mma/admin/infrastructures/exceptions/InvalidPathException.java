
/*
* This handles exceptions when reading files
 */
package org.helmo.mma.admin.infrastructures.exceptions;

/**
 * This class handles the file path exception
 */
public class InvalidPathException extends Exception{
    /**
     * Constructor
     * @param message : The message to be displayed to the user when a file path exception occurs.
     */
    public InvalidPathException(String message){
        super(message);
    }
}
