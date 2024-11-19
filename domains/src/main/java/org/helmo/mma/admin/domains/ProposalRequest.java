package org.helmo.mma.admin.domains;

import java.time.Duration;
import java.time.LocalDate;

public record ProposalRequest(LocalDate requestedDate, Duration duration, int nbPerson, int capacity) {
}
