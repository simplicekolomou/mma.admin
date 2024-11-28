package org.helmo.mma.admin.domains.exceptions;

/**
 * This class is used to throw an exception when a resource is not available.
 */
public class ResourceNotAvailableException extends Exception {
    /**
     * This constructor initializes the message of the exception.
     * @param message : the message of the exception
     */
    public ResourceNotAvailableException(String message) {
        super(message);
    }
}
