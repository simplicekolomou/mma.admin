package org.helmo.mma.admin.domains;

import java.time.LocalDate;
import java.time.LocalTime;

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
public record Event(String idRoom, String matricule, String email, LocalDate beginDate, LocalDate endDate, LocalTime beginTime, LocalTime endTime, String description, String summary){}
