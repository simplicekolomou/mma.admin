package org.helmo.mma.admin.presentations;

import org.helmo.mma.admin.domains.ProposalGenerator;
import org.helmo.mma.admin.domains.ReservationRequest;
import org.helmo.mma.admin.domains.ports.IReservationDto;
import org.helmo.mma.admin.domains.ports.IMyCalendar;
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
    ReservationRequest request;
    @Mock
    IReservationDto eventMapper;
    @Mock
    ProposalGenerator proposalGenerator;

    @BeforeEach
    void setUp() {
        calendar = mock(IMyCalendar.class);
        request = mock(ReservationRequest.class);
        eventMapper = mock(IReservationDto.class);
        proposalGenerator = mock(ProposalGenerator.class);
        services = new PresenterServices(calendar, request, eventMapper, proposalGenerator);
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
        assertNotNull(services.eventMapper());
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