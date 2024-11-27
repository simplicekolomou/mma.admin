package org.helmo.mma.admin.app;

import joptsimple.OptionException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDate;

public class Program {
    private static final Logger LOGGER = LogManager.getLogger();
    public static void main(String[] args) {
        try {
            ArgumentValidator validator = new ArgumentValidator(args);
            ApplicationLauncher launcher = new ApplicationLauncher();

            if (validator.hasValidFileOptions()) {
                launcher.launch(validator.getFileOptions(), null);
            } else if (validator.hasValidDbOptions()) {
                launcher.launch(null, validator.getDbOptions());
            }else if (!validator.hasValidDbOptions()){
                LOGGER.info("argument requis dir ou db manquant ou incorrect");
            }
        } catch (OptionException e) {
            LOGGER.error("Erreur lors de la validation des arguments: " + e.getMessage());
        }
    }
}