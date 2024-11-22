package org.helmo.mma.admin.domains.entities;

import org.helmo.mma.admin.domains.Slot;

import java.time.LocalDate;

/**
 * This record represents a reservation.
 * @param idRoom : room's id
 * @param matricule : the number of the user responsible for the reservation.
 * @param date : reservation's date
 * @param slot : reservation's
 * @param description : reservation's description
 * @param nbPersonne : number of participants of reservation
 */
public record Reservation(String idRoom, String matricule, LocalDate date, Slot slot, String description, int nbPersonne) {
}
