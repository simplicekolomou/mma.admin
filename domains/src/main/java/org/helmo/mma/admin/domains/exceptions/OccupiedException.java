package org.helmo.mma.admin.domains.exceptions;

/**
 * This class represents the exception thrown if the room is occupied.
 */
public class OccupiedException extends Exception{
    /**
     * Constructor
     * @param message : the exception's message
     */
    public OccupiedException(String message){
        super(message);
    }
}
