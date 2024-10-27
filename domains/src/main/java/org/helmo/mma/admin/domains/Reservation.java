package org.helmo.mma.admin.domains;

import java.time.LocalDate;

/**
 * This record represents a reservation.
 * @param idRoom : room's id
 * @param matricule : the number of the user responsible for the reservation.
 * @param date : reservation's date
 * @param slot : reservation's
 * @param description : reservation's description
 * @param summary : reservation's summary
 * @param nbPersonne : number of participants of reservation
 */
public record Reservation(String idRoom, String matricule, LocalDate date, Slot slot, String description, String summary, int nbPersonne) {
}
