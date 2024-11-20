package org.helmo.mma.admin.app;
import joptsimple.OptionException;

public class Program {
    public static void main(String[] args) {
        try {
            ArgumentValidator validator = new ArgumentValidator(args);
            if(validator.isDbOption()){
                System.out.println("Arguments de connexion à la base de données");

            }else{
                System.out.println("Arguments de fichier");
            }
            ApplicationLauncher launcher = new ApplicationLauncher();
            if (validator.hasValidFileOptions() || validator.hasValidFileOptions()) {
                System.out.println("File options: " + validator.hasValidDbOptions());
                System.out.println("DB options: " + validator.hasValidDbOptions());
                launcher.launch(validator.getFileOptions(), validator.getDbOptions());
            } else {
                System.err.println("Arguments requis manquants ou incorrects");
            }
        } catch (OptionException e) {
            System.err.println("Erreur lors de la validation des arguments: " + e.getMessage());
        }
    }
}
