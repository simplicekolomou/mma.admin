package org.helmo.mma.admin.presentations;

import org.helmo.mma.admin.domains.ProposalGenerator;
import org.helmo.mma.admin.domains.ReservationRequest;
import org.helmo.mma.admin.domains.services.IEventDTO;
import org.helmo.mma.admin.domains.services.IMyCalendar;

public interface IPresenterServices {
    IMyCalendar calendar();
    ReservationRequest request();
    IEventDTO eventMapper();
    ProposalGenerator proposalGenerator();
}
