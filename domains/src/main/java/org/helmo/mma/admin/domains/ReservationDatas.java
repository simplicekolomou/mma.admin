package org.helmo.mma.admin.domains;

import java.time.LocalDate;

public record ReservationDatas(String room, int capacity, String user, String amtricule, String email, String description, LocalDate date, Slot slot) {
}
