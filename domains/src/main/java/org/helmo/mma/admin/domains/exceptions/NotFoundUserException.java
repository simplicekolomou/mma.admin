package org.helmo.mma.admin.domains.exceptions;

/**
 * This class represents the exception thrown if the user is not found.
 */
public class NotFoundUserException extends Exception {
    /**
     * Constructor
     * @param message : the exception's message
     */
    public NotFoundUserException(String message){
        super(message);
    }
}
