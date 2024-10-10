package org.helmo.mma.admin.views;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.presentations.IView;
import org.helmo.mma.admin.presentations.Presenter;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * This class handles data display
 */
public class View implements IView {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Presenter presenter;

    /**
     * Constructor
     * @param presenter : the presenter
     */
    public View(Presenter presenter){
        this.presenter = presenter;
    }

    public void menu(){
        Scanner sc = new Scanner(System.in);
        int choix = -1;
        System.out.println("1. Disponibilité pour une autre date");
        System.out.println("2. Quitter");
        do {
            System.out.print("Votre choix : ");
            if (sc.hasNextInt()) {
                choix = sc.nextInt();
                if (choix != 1 && choix != 2) {
                    System.out.println("Veuillez choisir entre 1 et 2.");
                }
            } else {
                System.out.println("Entrée invalide. Veuillez encoder un nombre entier.");
                sc.next();
            }
        } while (choix != 1 && choix != 2);
        sc.close();
        if(choix == 1){
            setDate();
        }else{
            System.out.println("Fin du programme!");
        }
        sc.close();
    }

    public void setDate() {
        Scanner sc = new Scanner(System.in);
        String regEx = "^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])$";
        Pattern pattern = Pattern.compile(regEx);
        String date = "";
        boolean isValid = false;
        System.out.print("Encoder la date pour laquelle vous voulez connaitre les disponibilités (format YYYY-MM-DD) : ");
        try(BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))){
            date = reader.readLine();
            System.out.println(date);
        }catch (IOException e){
            e.printStackTrace();
        }
    }
    @Override
    public void displayGrid() {
        presenter.prepareGrid();
        StringBuilder grid = presenter.getWorkingGrid();
        System.out.println("Disponibilités du : "+presenter.getDate());
        System.out.println(grid.toString());
    }
}
