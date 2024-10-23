/*
*This class manages resevations
 */
package org.helmo.mma.admin.domains.entities;

import org.helmo.mma.admin.domains.Slot;

import java.time.LocalDate;
import java.util.Objects;

public record Event(String idRoom, String email, String name, String matricule, LocalDate date, Slot slot, String description, String summary) {
    @Override
    public String toString() {
        return "Event{" +
                "idRoom='" + idRoom + '\'' +
                ", email='" + email + '\'' +
                ", name='" + name + '\'' +
                ", matricule='" + matricule + '\'' +
                ", date=" + date +
                ", slot=" + slot +
                ", description='" + description + '\'' +
                ", summary='" + summary + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Event that = (Event) o;
        return Objects.equals(idRoom, that.idRoom) && Objects.equals(matricule, that.matricule) && Objects.equals(date, that.date) && Objects.equals(slot, that.slot) && Objects.equals(description, that.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idRoom, matricule, date, slot, description);
    }
}
