package org.helmo.mma.admin.app;

import joptsimple.OptionException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.exceptions.NoConnexionException;

/**
 * This class is the entry point of the application
 */
public class Program {
    private static final Logger LOGGER = LogManager.getLogger();

    /**
     * Main method
     * @param args : the arguments passed to the application
     */
    public static void main(String[] args) {
        try {
            ArgumentValidator validator = new ArgumentValidator(args);
            ApplicationLauncher launcher = new ApplicationLauncher();
            launcher.launchApplication(validator);
        } catch (OptionException e) {
            LOGGER.error("Erreur lors de la validation des arguments: " + e.getMessage());
        } catch (NoConnexionException e) {
            LOGGER.error("Impossible de se connecter à la base de données");
        }
    }
}