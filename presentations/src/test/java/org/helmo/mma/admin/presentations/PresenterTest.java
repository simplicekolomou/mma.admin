package org.helmo.mma.admin.presentations;

import org.helmo.mma.admin.domains.Calendar;
import org.helmo.mma.admin.domains.ProposalGenerator;
import org.helmo.mma.admin.domains.ReservationRequest;
import org.helmo.mma.admin.domains.services.ICalendar;
import org.helmo.mma.admin.domains.services.IEventDTO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.io.BufferedReader;
import java.io.IOException;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PresenterTest {
    @Mock
    private PresenterFormatter formatter;
    @Mock
    private IView view;
    @Mock
    private ICalendar calendar;
    @Mock
    private ReservationRequest request;
    @Mock
    private IEventDTO eventMapper;
    @Mock
    private ProposalGenerator proposalGenerator;
    @Mock
    private BufferedReader reader;
    private Presenter presenter;

    @BeforeEach
    void setUp() {
        formatter = mock(PresenterFormatter.class);
        calendar = mock(ICalendar.class);
        request = mock(ReservationRequest.class);
        eventMapper = mock(IEventDTO.class);
        proposalGenerator = mock(ProposalGenerator.class);
        reader = mock(BufferedReader.class);
        view = mock(IView.class);
        presenter = new Presenter(formatter, view, calendar, request, eventMapper, proposalGenerator);
    }

    @Test
    void should_construct_presenter() {
        assertNotNull(presenter);
    }

}