/*
*This class manages resevations
 */
package org.helmo.mma.admin.domains;

import java.sql.Time;
import java.time.LocalDate;

public class Reservation {
    private String idSalle;
    private String userMatricule;
    private LocalDate date;
    private Time beginTime;
    private Time endTime;
    private String description;
    private int nombrePersonne;
    /*
    *Constructeur
     */
    public Reservation(String id, String matricule, LocalDate d, Time begin, Time end, String desc, int nbPersonne){
        idSalle = id;
        userMatricule = matricule;
        date = d;
        beginTime = begin;
        endTime = end;
        description = desc;
        nombrePersonne = nbPersonne;
    }

    public String getIdSalle() {
        return idSalle;
    }

    public String getUserMatricule() {
        return userMatricule;
    }

    public LocalDate getDate() {
        return date;
    }

    public Time getBeginTime() {
        return beginTime;
    }

    public Time getEndTime() {
        return endTime;
    }

    public String getDescription() {
        return description;
    }

    public int getNombrePersonne() {
        return nombrePersonne;
    }
}
