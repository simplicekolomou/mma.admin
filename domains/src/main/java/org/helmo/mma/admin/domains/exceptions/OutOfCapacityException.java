package org.helmo.mma.admin.domains.exceptions;

/**
 * This class represents the exception thrown if the room's capacity isn't sufficient.
 */
public class OutOfCapacityException extends Exception{
    /**
     * Constructor
     * @param message : the exception's message
     */
    public OutOfCapacityException(String message){
        super(message);
    }
}
