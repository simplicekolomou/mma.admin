package org.helmo.mma.admin.domains;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

/**
 *  This record manages events
 * @param idRoom : room id
 * @param matricule : the organizer's matricule
 * @param email : the organizer's email
 * @param beginDate : begin date
 * @param endDate : end date
 * @param beginTime : begin time
 * @param endTime : end time
 * @param description : event's description
 * @param summary : event's summary
 */
public record Event(String idRoom, String matricule, String email, LocalDate beginDate, LocalDate endDate, LocalTime beginTime, LocalTime endTime, String description, String summary){
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Event event = (Event) o;
        return Objects.equals(idRoom, event.idRoom) && Objects.equals(matricule, event.matricule) && Objects.equals(email, event.email) && Objects.equals(beginDate, event.beginDate) && Objects.equals(endDate, event.endDate) && Objects.equals(beginTime, event.beginTime) && Objects.equals(endTime, event.endTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idRoom, matricule, email, beginDate, endDate, beginTime, endTime);
    }
}
