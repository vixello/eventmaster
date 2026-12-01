package com.vixello.tickets.domain.controllers;

import com.vixello.tickets.domain.CreateEventRequest;
import com.vixello.tickets.domain.UpdateEventRequest;
import com.vixello.tickets.domain.dtos.*;
import com.vixello.tickets.domain.entities.Event;
import com.vixello.tickets.domain.entities.OrganizerRole;
import com.vixello.tickets.domain.mappers.EventMapper;
import com.vixello.tickets.services.EventService;
import com.vixello.tickets.services.OrganizerAccessService;
import com.vixello.tickets.services.UserService;
import com.vixello.tickets.util.UserUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizers/{organizerId}/events")
@RequiredArgsConstructor
public class EventController {
    private final EventMapper eventMapper;
    private final EventService eventService;
    private final UserService userService;
    private final OrganizerAccessService organizerAccessService;


    @PostMapping
    public ResponseEntity<CreateEventResponseDto> createEvent(
            @AuthenticationPrincipal OidcUser oidcUser,
            @PathVariable UUID organizerId,
            @Valid @RequestBody CreateEventRequestDto createEventRequestDto
            ) throws AccessDeniedException {

        UUID userId = userService.getLocalUserId(oidcUser);

        organizerAccessService.requireRole(userId, organizerId, Set.of(OrganizerRole.ADMIN, OrganizerRole.EDITOR));
        CreateEventRequest createEventRequest = eventMapper.fromDto(createEventRequestDto);

        Event createdEvent = eventService.createEvent(organizerId, createEventRequest);
        CreateEventResponseDto createdEventResponseDto = eventMapper.toDto(createdEvent);
        return new ResponseEntity<>(createdEventResponseDto, HttpStatus.CREATED);
    }

    @GetMapping()
    public ResponseEntity<Page<ListEventResponseDto>> listEvents(
            @AuthenticationPrincipal OidcUser oidcUser,
            @PathVariable UUID organizerId,
            Pageable pageable
            ) throws AccessDeniedException {
        UUID userId = userService.getLocalUserId(oidcUser);

        organizerAccessService.requireMembership(organizerId, organizerId);

        Page<Event> events = eventService.listEventForOrganizer(organizerId, pageable);
        return ResponseEntity.ok(events.map(eventMapper::toListEventResponseDto));
    }

    @GetMapping(path = "/{eventId}")
    public ResponseEntity<GetEventDetailsResponseDto> getEvent(
            @AuthenticationPrincipal OidcUser  oidcUser,
            @PathVariable UUID organizerId,
            @PathVariable UUID eventId
            ) throws AccessDeniedException {
        UUID userId = userService.getLocalUserId(oidcUser);

        organizerAccessService.requireRole(userId, organizerId, Set.of(OrganizerRole.ADMIN, OrganizerRole.EDITOR));

        return eventService.getEventByOrganizer(organizerId, eventId)
                .map(eventMapper::toGetEventDetailsResponseDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping(path = "/{eventId}")
    public ResponseEntity<UpdateEventResponseDto> updateEvent(@AuthenticationPrincipal OidcUser  oidcUser,
                                                              @PathVariable UUID organizerId,
                                                              @PathVariable UUID eventId,
                                                              @Valid @RequestBody UpdateEventRequestDto updateEventRequestDto
                                                              ) throws AccessDeniedException {
        UUID userId = userService.getLocalUserId(oidcUser);

        organizerAccessService.requireRole(userId, organizerId, Set.of(OrganizerRole.ADMIN, OrganizerRole.EDITOR));

        UpdateEventRequest updateEventRequest = eventMapper.fromDto(updateEventRequestDto);
        Event updatedEvent = eventService.updateEventForOrganizer(organizerId, eventId, updateEventRequest);

        UpdateEventResponseDto updateEventResponseDto = eventMapper.toUpdateEventResponseDto(updatedEvent);

        return ResponseEntity.ok(updateEventResponseDto);
    }

    @DeleteMapping("/{eventId}")
    public ResponseEntity<Void> deleteEvent(
            @AuthenticationPrincipal OidcUser oidcUser,
            @PathVariable UUID organizerId,
            @PathVariable UUID eventId) throws AccessDeniedException {

        UUID userId = userService.getLocalUserId(oidcUser);

        organizerAccessService.requireRole(
                userId, organizerId,
                Set.of(OrganizerRole.ADMIN)
        );

        eventService.deleteEventForOrganizer(organizerId, eventId);

        return ResponseEntity.noContent().build();
    }
}
