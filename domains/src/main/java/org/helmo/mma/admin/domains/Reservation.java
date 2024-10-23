package org.helmo.mma.admin.domains;

import java.time.LocalDate;

public record Reservation(String idRoom, String matricule, LocalDate date, Slot slot, String description, String summary, int nbPersonne) {
}
