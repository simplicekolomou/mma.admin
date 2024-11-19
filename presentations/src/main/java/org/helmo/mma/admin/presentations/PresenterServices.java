package org.helmo.mma.admin.presentations;

import org.helmo.mma.admin.domains.ProposalGenerator;
import org.helmo.mma.admin.domains.ReservationRequest;
import org.helmo.mma.admin.domains.services.IEventDTO;
import org.helmo.mma.admin.domains.services.IMyCalendar;

/**
 * This record manages the presenter services
 */
public record PresenterServices(IMyCalendar calendar, ReservationRequest request, IEventDTO eventMapper,
                                ProposalGenerator proposalGenerator) implements IPresenterServices {
}
