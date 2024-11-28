package org.helmo.mma.admin.presentations;

import org.helmo.mma.admin.domains.ProposalGenerator;
import org.helmo.mma.admin.domains.ReservationValidator;
import org.helmo.mma.admin.domains.ports.IReservationDto;
import org.helmo.mma.admin.domains.ports.IMyCalendar;
import org.helmo.mma.admin.domains.ports.ServiceDao;

/**
 * This interface is used to manage the presenter services manager
 */
public interface IPresenterServices {
    /**
     * This method returns the calendar
     * @return the calendar
     */
    IMyCalendar calendar();

    /**
     * This method returns the request validator
     * @return the request validator
     */
    ReservationValidator request();

    /**
     * This method returns the reservation mapper
     * @return the reservation mapper
     */
    IReservationDto reservationMapper();

    /**
     * This method returns the proposal generator
     * @return the proposal generator
     */
    ProposalGenerator proposalGenerator();

    /**
     * This method returns the proposal services
     * @return the proposal services
     */
    ServiceDao proposalServices();
}
