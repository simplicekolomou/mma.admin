package org.helmo.mma.admin.domains.exceptions;

/**
 * This class represents the exception thrown if the room is not found.
 */
public class NotFoundRoomException extends Exception{
    /**
     * Constructor
     * @param message : the exception's message
     */
        public NotFoundRoomException(String message){
            super(message);
        }
}
