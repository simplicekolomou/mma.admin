package org.helmo.mma.admin.domains;

import java.time.LocalTime;
import java.util.Objects;

/**
 * This record memorizes the slots
 * @param start : the start time
 * @param end : the end time
 */
public record Slot(LocalTime start, LocalTime end) {
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Slot slot = (Slot) o;
        return Objects.equals(start, slot.start) && Objects.equals(end, slot.end);
    }

    @Override
    public int hashCode() {
        return Objects.hash(start, end);
    }

    @Override
    public String toString() {
        return start + " - " + end;
    }
}
