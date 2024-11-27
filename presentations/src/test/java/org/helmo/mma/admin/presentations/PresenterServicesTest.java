package org.helmo.mma.admin.presentations;

import org.helmo.mma.admin.domains.ProposalGenerator;
import org.helmo.mma.admin.domains.ReservationValidator;
import org.helmo.mma.admin.domains.ports.IReservationDto;
import org.helmo.mma.admin.domains.ports.IMyCalendar;
import org.helmo.mma.admin.domains.ports.ServiceDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

class PresenterServicesTest {
    IPresenterServices services;
    @Mock
    IMyCalendar calendar;
    @Mock
    ReservationValidator request;
    @Mock
    IReservationDto reservationDto;
    @Mock
    ProposalGenerator proposalGenerator;
    @Mock
    private ServiceDao serviceDao;

    @BeforeEach
    void setUp() {
        calendar = mock(IMyCalendar.class);
        request = mock(ReservationValidator.class);
        reservationDto = mock(IReservationDto.class);
        proposalGenerator = mock(ProposalGenerator.class);
        serviceDao = mock(ServiceDao.class);
        services = new PresenterServices(calendar, request, reservationDto, proposalGenerator, serviceDao);
    }

    @Test
    void should_return_a_PresenterServices_instance() {
        assertNotNull(services);
    }

    @Test
    void should_return_a_PresenterServices_instance_with_calendar() {
        assertNotNull(services.calendar());
    }

    @Test
    void should_return_a_PresenterServices_instance_with_request() {
        assertNotNull(services.request());
    }

    @Test
    void should_return_a_PresenterServices_instance_with_eventMapper() {
        assertNotNull(services.reservationMapper());
    }

    @Test
    void should_return_a_PresenterServices_instance_with_proposalGenerator() {
        assertNotNull(services.proposalGenerator());
    }

    @Test
    void should_return_a_PresenterServices_instance_with_calendar_and_request() {
        assertNotNull(services.calendar());
        assertNotNull(services.request());
    }
}