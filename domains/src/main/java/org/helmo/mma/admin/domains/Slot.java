package org.helmo.mma.admin.domains;

import java.time.LocalTime;

/**
 * This record memorizes the slots
 * @param begin : the begin time
 * @param end : the end time
 */
public record Slot(LocalTime begin, LocalTime end) {
}
