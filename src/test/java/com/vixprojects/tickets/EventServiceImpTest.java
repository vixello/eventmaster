package com.vixprojects.tickets;

import com.vixprojects.tickets.domain.CreateEventRequest;
import com.vixprojects.tickets.domain.UpdateEventRequest;
import com.vixprojects.tickets.domain.entities.Event;
import com.vixprojects.tickets.domain.entities.EventStatusEnum;
import com.vixprojects.tickets.domain.entities.Organizer;
import com.vixprojects.tickets.repositories.EventRepository;
import com.vixprojects.tickets.repositories.OrganizerRepository;
import com.vixprojects.tickets.services.impl.EventServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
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
        eventRequest.setTicketTypes(List.of());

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

    @Test
    public void shouldListEventsForExistingOrganizer(){
        UUID organizerId = UUID.randomUUID();
        Pageable pageable = PageRequest.of(0, 10);

        Page<Event> expectedEvents = new PageImpl<Event>(List.of());

        when(organizerRepository.existsById(organizerId))
                .thenReturn(true);


        when(eventRepository.findByOrganizerId(organizerId, pageable))
                .thenReturn(expectedEvents);

        Page<Event> result = eventService.listEventForOrganizer(organizerId, pageable);
        assertSame(expectedEvents, result);

        verify(organizerRepository).existsById(organizerId);
        verify(eventRepository).findByOrganizerId(organizerId, pageable);

        verifyNoMoreInteractions(eventRepository, organizerRepository);
    }

    @Test
    public void shouldDeleteEventForExistingOrganizer(){
        UUID organizerId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        Event event = new Event();

        when(eventRepository.findByIdAndOrganizerId(eventId, organizerId))
                .thenReturn(Optional.of(event));

        eventService.deleteEventForOrganizer(organizerId, eventId);

        verify(eventRepository).findByIdAndOrganizerId(eventId, organizerId);
        verify(eventRepository).delete(event);

        verifyNoMoreInteractions(eventRepository, organizerRepository);
    }

    @Test
    public void shouldUpdateEventForOrganizer(){
        UUID eventId = UUID.randomUUID();
        UUID organizerId = UUID.randomUUID();

        UpdateEventRequest request = new UpdateEventRequest();
        request.setId(eventId);
        request.setName("Updated event");
        request.setVenue("Warsaw");

        Event existingEvent = new Event();
        existingEvent.setId(eventId);
        existingEvent.setName("Old event");
        existingEvent.setVenue("Krakow");

        when(eventRepository.findByIdAndOrganizerId(eventId, organizerId))
                .thenReturn(Optional.of(existingEvent));

        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Event result = eventService.updateEventForOrganizer(organizerId, eventId, request);

        assertSame(result, existingEvent);

        assertEquals("Updated event", result.getName());
        assertEquals("Warsaw", result.getVenue());

        verify(eventRepository).findByIdAndOrganizerId(eventId, organizerId);
        verify(eventRepository).save(existingEvent);
        verifyNoMoreInteractions(eventRepository);
    }

    @Test
    public void shouldListPublishedEvents(){
        Pageable pageable = PageRequest.of(0,10);

        Event publishedEvent = new Event();
        publishedEvent.setStatus(EventStatusEnum.PUBLISHED);

        Page<Event> expectedEvents = new PageImpl<>(List.of(publishedEvent));

        when(eventRepository.findByStatus(EventStatusEnum.PUBLISHED, pageable))
                .thenReturn(expectedEvents);

        Page<Event> result = eventService.listPublishedEvents(pageable);

        assertSame(expectedEvents, result);
        assertEquals(1, result.getTotalElements());
        assertEquals(EventStatusEnum.PUBLISHED, result.getContent().getFirst().getStatus());
        verify(eventRepository).findByStatus(EventStatusEnum.PUBLISHED, pageable);
        verifyNoMoreInteractions(eventRepository);
    }

    @Test
    public void shouldReturnPublishedEvent(){
        UUID eventId = UUID.randomUUID();
        Event publishedEvent = new Event();
        publishedEvent.setId(eventId);

        when(eventRepository.findByIdAndStatus(eventId, EventStatusEnum.PUBLISHED))
                .thenReturn(Optional.of(publishedEvent));

        Optional<Event> result = eventService.getPublishedEvent(eventId);

        assertTrue(result.isPresent());
        assertSame(result.get(), publishedEvent);
        verify(eventRepository).findByIdAndStatus(eventId, EventStatusEnum.PUBLISHED);
        verifyNoMoreInteractions(eventRepository);
    }

    @Test
    public void shouldReturnEventsBySearchTerm() {
        UUID eventId = UUID.randomUUID();

        Event event = new Event();
        event.setId(eventId);
        event.setStatus(EventStatusEnum.PUBLISHED);

        String searchTerm = "concert";
        String dateFrom = "2026-01-01";
        String dateTo = "2026-12-31";

        Pageable pageable = PageRequest.of(0,10);
        Page<Event> expectedEvents = new PageImpl<>(List.of(event));

        when(eventRepository.searchEvents(
                searchTerm,
                dateFrom,
                dateTo,
                pageable
        )).thenReturn(expectedEvents);

        Page<Event> result = eventService.searchPublishedEvents(
                searchTerm,
                dateFrom,
                dateTo,
                pageable
        );

        assertSame(result, expectedEvents);
        assertEquals(1, result.getTotalElements());
        assertEquals(eventId, result.getContent().getFirst().getId());
        verify(eventRepository).searchEvents(
                searchTerm,
                dateFrom,
                dateTo,
                pageable
        );
    }
}
