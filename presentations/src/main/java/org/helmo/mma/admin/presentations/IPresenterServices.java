package org.helmo.mma.admin.presentations;

import org.helmo.mma.admin.domains.ProposalGenerator;
import org.helmo.mma.admin.domains.ReservationValidator;
import org.helmo.mma.admin.domains.ports.IReservationDto;
import org.helmo.mma.admin.domains.ports.IMyCalendar;
import org.helmo.mma.admin.domains.ports.ServiceDao;

public interface IPresenterServices {
    IMyCalendar calendar();
    ReservationValidator request();
    IReservationDto reservationMapper();
    ProposalGenerator proposalGenerator();
    ServiceDao proposalServices();
}
