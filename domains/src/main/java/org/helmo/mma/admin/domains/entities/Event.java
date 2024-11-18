/*
*This class manages resevations
 */
package org.helmo.mma.admin.domains.entities;

import org.helmo.mma.admin.domains.Slot;

import java.time.LocalDate;

public record Event(String idRoom, String email, String name, String matricule, LocalDate date, Slot slot, String description) {}
