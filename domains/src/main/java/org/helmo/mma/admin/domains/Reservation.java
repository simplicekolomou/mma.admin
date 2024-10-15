/*
*This class manages resevations
 */
package org.helmo.mma.admin.domains;

import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;

public class Reservation {
    private String idSalle;
    private String userMatricule;
    private LocalDate date;
    private LocalTime beginTime;
    private LocalTime endTime;
    private String description;
    private int nombrePersonne;
    /*
    *Constructeur
     */
    public Reservation(String id, String matricule, LocalDate date, LocalTime begin, LocalTime end, String description, int nbPersonne){
        this.idSalle = id;
        this.userMatricule = matricule;
        this.date = date;
        this.beginTime = begin;
        this.endTime = end;
        this.description = description;
        this.nombrePersonne = nbPersonne;
    }

    /**
     *
     * @return
     */

    public String getIdSalle() {
        return idSalle;
    }

    public String getUserMatricule() {
        return userMatricule;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getBeginTime() {
        return beginTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public String getDescription() {
        return description;
    }

    public int getNombrePersonne() {
        return nombrePersonne;
    }
}
