package org.helmo.mma.admin.presentations;

import org.helmo.mma.admin.domains.ProposalGenerator;
import org.helmo.mma.admin.domains.ReservationRequest;
import org.helmo.mma.admin.domains.entities.Service;
import org.helmo.mma.admin.domains.ports.IReservationDto;
import org.helmo.mma.admin.domains.ports.IMyCalendar;
import org.helmo.mma.admin.domains.ports.ServiceDao;

import java.util.List;

public interface IPresenterServices {
    IMyCalendar calendar();
    ReservationRequest request();
    IReservationDto eventMapper();
    ProposalGenerator proposalGenerator();
    ServiceDao proposalServices();
}
