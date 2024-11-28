package org.helmo.mma.admin.domains.exceptions;

/**
 * This class is used to handle the exception when there is no connexion to the database
 */
public class NoConnexionException extends Exception {

    /**
     * Constructor
     * @param message : the message to display
     */
    public NoConnexionException(String message) {
        super(message);
    }
}
