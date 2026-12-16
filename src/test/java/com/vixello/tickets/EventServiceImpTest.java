package com.vixello.tickets;

import com.vixello.tickets.domain.CreateEventRequest;
import com.vixello.tickets.domain.entities.Event;
import com.vixello.tickets.domain.entities.Organizer;
import com.vixello.tickets.repositories.EventRepository;
import com.vixello.tickets.repositories.OrganizerRepository;
import com.vixello.tickets.services.impl.EventServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EventServiceImpTest {
    @Mock
    private EventRepository eventRepository;

    @Mock
    private OrganizerRepository organizerRepository;

    @InjectMocks
    private EventServiceImpl eventService;

    @Test
    void shouldCreateAnEvent(){
        UUID organizerId = UUID.randomUUID();

        CreateEventRequest eventRequest = new CreateEventRequest();
        eventRequest.setName("Test Create Event");

        Organizer organizer = new Organizer();
        organizer.setId(organizerId);

        Event savedEvent = new Event();

        when(organizerRepository.findById(organizerId))
                .thenReturn(Optional.of(organizer));

        when(eventRepository.save(any(Event.class)))
                .thenReturn(savedEvent);


        Event result = eventService.createEvent(organizerId, eventRequest);
        assertSame(savedEvent, result);

        ArgumentCaptor<Event> captor = ArgumentCaptor.forClass(Event.class);
        verify(eventRepository).save(captor.capture());

        assertEquals("Test Create Event", captor.getValue().getName());
        assertSame(organizer, captor.getValue().getOrganizer());

        verify(organizerRepository).findById(organizerId);
        verifyNoMoreInteractions(eventRepository, organizerRepository);
    }
}
