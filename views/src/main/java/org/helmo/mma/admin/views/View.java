package org.helmo.mma.admin.views;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.presentations.IView;
import java.util.Scanner;

/**
 * This class handles data display
 */
public class View implements IView {
    private static final Logger LOGGER = LogManager.getLogger();
    @Override
    public void displayGrid(StringBuilder grid, String date) {
        System.out.println("Disponibilités du : "+ date);
        System.out.println(grid.toString());
    }

    @Override
    public int menu(Scanner sc) {
        int choice;
        do {
            System.out.println("1. Disponibilité pour une autre date");
            System.out.println("2. Encoder une reservation");
            System.out.println("3. Consulter une reservation");
            System.out.println("4. Chercher une disponible");
            System.out.println("5. Quitter");
            System.out.print("Votre choix : ");
            while (!sc.hasNextInt()) {
                System.out.println("Entrée invalide! Veuillez choisir entre 1 et 5.");
                sc.next(); // Clear the invalid input
                System.out.print("Votre choix : ");
            }
            choice = sc.nextInt();
            if (choice < 1 || choice > 5) {
                System.out.println("Entrée invalide! Veuillez choisir entre 1 et 5.");
            }
        } while (choice < 1 || choice > 5);
        return choice;
    }
    @Override
    public void displayEvent(StringBuilder event){
        System.out.println(event);
    }

    @Override
    public void displayProposals(StringBuilder proposals) {
        System.out.println(proposals);
    }
}
