package com.vixello.tickets;

import com.vixello.tickets.domain.CreateEventRequest;
import com.vixello.tickets.domain.UpdateEventRequest;
import com.vixello.tickets.domain.dtos.CreateEventRequestDto;
import com.vixello.tickets.domain.dtos.CreateTicketTypeRequestDto;
import com.vixello.tickets.domain.dtos.UpdateEventRequestDto;
import com.vixello.tickets.domain.dtos.UpdateTicketTypeRequestDto;
import com.vixello.tickets.domain.entities.*;
import com.vixello.tickets.services.EventService;
import com.vixello.tickets.services.OrganizerAccessService;
import com.vixello.tickets.services.UserService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private EventService eventService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private OrganizerAccessService organizerAccessService;


    @Test
    void shouldCreateEventWhenUserIsAdmin() throws Exception{
        UUID userId = UUID.randomUUID();
        UUID organizerId = UUID.randomUUID();

        LocalDateTime start = LocalDateTime.of(2027, 6, 15, 18, 0);
        LocalDateTime end = LocalDateTime.of(2027, 6, 15, 22, 0);
        LocalDateTime saleStart = LocalDateTime.of(2027, 6, 1, 12, 0);
        LocalDateTime saleEnd = start.minusHours(1);

        CreateTicketTypeRequestDto ticketTypeDto = new CreateTicketTypeRequestDto();
        ticketTypeDto.setName("Standard");
        ticketTypeDto.setPrice(50.00);
        ticketTypeDto.setTotalAvailable(100);

        CreateEventRequestDto requestDto = new CreateEventRequestDto();
        requestDto.setName("Test Event");
        requestDto.setVenue("Warsaw Stadium");
        requestDto.setStart(start);
        requestDto.setEnd(end);
        requestDto.setSaleStart(saleStart);
        requestDto.setSaleEnd(saleEnd);
        requestDto.setStatus(EventStatusEnum.PUBLISHED);
        requestDto.setTicketTypes(List.of(ticketTypeDto));

        String requestBody = objectMapper.writeValueAsString(requestDto);

        UUID eventId = UUID.randomUUID();

        Event createdEvent = new Event();
        createdEvent.setId(eventId);
        createdEvent.setName("Test Event");
        createdEvent.setVenue("Warsaw Stadium");
        createdEvent.setStart(start);
        createdEvent.setEnd(end);
        createdEvent.setSaleStart(saleStart);
        createdEvent.setSaleEnd(saleEnd);
        createdEvent.setStatus(EventStatusEnum.PUBLISHED);

        when(userService.getLocalUserId(any())).thenReturn(userId);
        when(eventService.createEvent(eq(organizerId), any(CreateEventRequest.class))).thenReturn(createdEvent);
        mockMvc.perform(post(
                "/api/v1/organizers/{organizerId}/events",
                organizerId
                )
                .with(oidcLogin()
                        .idToken(token -> token
                                .claim("sub", UUID.randomUUID().toString())
                                .claim("email", "test@example.com")
                                .claim("name", "Test User")
                                .claim("preferred_username", "testuser")
                                .claim("given_name", "Test")
                                .claim("family_name", "User")
                        )
                )
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(eventId.toString()))
                .andExpect(jsonPath("$.name").value("Test Event"))
                .andExpect(jsonPath("$.venue").value("Warsaw Stadium"));

        // Assert - verify interactions
        verify(userService).getLocalUserId(any());

        verify(organizerAccessService).requireRole(
                eq(userId),
                eq(organizerId),
                eq(Set.of(OrganizerRole.ADMIN, OrganizerRole.EDITOR))
        );

        verify(eventService).createEvent(
                eq(organizerId),
                any(CreateEventRequest.class)
        );
    }

    @Test
    void shouldGetEventWhenUserIsInOrganization() throws Exception{
        UUID userId = UUID.randomUUID();
        UUID organizerId = UUID.randomUUID();

        LocalDateTime start = LocalDateTime.of(2027, 6, 15, 18, 0);
        LocalDateTime end = LocalDateTime.of(2027, 6, 15, 22, 0);
        LocalDateTime saleStart = LocalDateTime.of(2027, 6, 1, 12, 0);
        LocalDateTime saleEnd = start.minusHours(1);
        UUID eventId = UUID.randomUUID();

        when(userService.getLocalUserId(any())).thenReturn(userId);

        Event createdEvent = new Event();
        createdEvent.setId(eventId);
        createdEvent.setName("Test Event");
        createdEvent.setVenue("Warsaw Stadium");
        createdEvent.setStart(start);
        createdEvent.setEnd(end);
        createdEvent.setSaleStart(saleStart);
        createdEvent.setSaleEnd(saleEnd);
        createdEvent.setStatus(EventStatusEnum.PUBLISHED);

        when(eventService.getEventByOrganizer(
                eq(organizerId),
                eq(eventId)
        )).thenReturn(Optional.of(createdEvent));

        mockMvc.perform(get(
                        "/api/v1/organizers/{organizerId}/events/{eventId}",
                        organizerId,
                        eventId
                )
                        .with(oidcLogin()
                                .idToken(token -> token
                                        .claim("sub", UUID.randomUUID().toString())
                                        .claim("email", "test@example.com")
                                        .claim("name", "Test User")
                                        .claim("preferred_username", "testuser")
                                        .claim("given_name", "Test")
                                        .claim("family_name", "User")
                                )
                        )
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(eventId.toString()))
                .andExpect(jsonPath("$.name").value("Test Event"))
                .andExpect(jsonPath("$.venue").value("Warsaw Stadium"));

        verify(userService).getLocalUserId(any());

        verify(organizerAccessService).requireMembership(
                eq(userId),
                eq(organizerId)
        );
        verify(eventService).getEventByOrganizer(
                eq(organizerId),
                eq(eventId)
        );
    }

    @Test
    void shouldUpdateEventAndUserIsEditorOrAdmin() throws Exception{
        UUID userId = UUID.randomUUID();
        UUID organizerId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();


        LocalDateTime start = LocalDateTime.of(2027, 12, 16, 18, 0);
        LocalDateTime end = LocalDateTime.of(2027, 12, 16, 22, 0);
        LocalDateTime saleStart = LocalDateTime.of(2027, 10, 10, 12, 0);
        LocalDateTime saleEnd = start.minusHours(1);

        UpdateTicketTypeRequestDto ticketTypeDto = new UpdateTicketTypeRequestDto();
        ticketTypeDto.setId(UUID.randomUUID());
        ticketTypeDto.setName("Standard");
        ticketTypeDto.setPrice(50.00);
        ticketTypeDto.setTotalAvailable(100);

        UpdateEventRequestDto requestDto = new UpdateEventRequestDto();
        requestDto.setId(eventId);
        requestDto.setName("Test Event Updated");
        requestDto.setVenue("New Warsaw Stadium");
        requestDto.setStart(start);
        requestDto.setEnd(end);
        requestDto.setSaleStart(saleStart);
        requestDto.setSaleEnd(saleEnd);
        requestDto.setStatus(EventStatusEnum.PUBLISHED);
        requestDto.setTicketTypes(List.of(ticketTypeDto));

        String requestBody = objectMapper.writeValueAsString(requestDto);

        Event updatedEvent = new Event();
        updatedEvent.setId(eventId);
        updatedEvent.setName("Test Event Updated");
        updatedEvent.setVenue("New Warsaw Stadium");
        updatedEvent.setStart(start);
        updatedEvent.setEnd(end);
        updatedEvent.setSaleStart(saleStart);
        updatedEvent.setSaleEnd(saleEnd);
        updatedEvent.setStatus(EventStatusEnum.PUBLISHED);

        when(userService.getLocalUserId(any())).thenReturn(userId);

        when(eventService.updateEventForOrganizer(
                eq(organizerId),
                eq(eventId),
                any(UpdateEventRequest.class)
        )).thenReturn(updatedEvent);

        mockMvc.perform(put(
                "/api/v1/organizers/{organizerId}/events/{eventId}",
                organizerId,
                eventId
                )
                .with(oidcLogin()
                        .idToken(token -> token
                                .claim("sub", UUID.randomUUID().toString())
                                .claim("email", "test@example.com")
                                .claim("name", "Test User")
                                .claim("preferred_username", "testuser")
                                .claim("given_name", "Test")
                                .claim("family_name", "User")
                                )
                        )
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(eventId.toString()))
                .andExpect(jsonPath("$.name").value("Test Event Updated"))
                .andExpect(jsonPath("$.venue").value("New Warsaw Stadium"));

        verify(userService).getLocalUserId(any());
        verify(organizerAccessService).requireRole(
                userId, organizerId,
                Set.of(OrganizerRole.ADMIN, OrganizerRole.EDITOR)
        );

        ArgumentCaptor<UpdateEventRequest> captor = ArgumentCaptor.forClass(UpdateEventRequest.class);

        verify(eventService).updateEventForOrganizer(
                eq(organizerId),
                eq(eventId),
                captor.capture()
        );

        assertEquals("Test Event Updated", captor.getValue().getName());
        assertEquals("New Warsaw Stadium", captor.getValue().getVenue());
    }

    @Test
    void shouldDeleteEventIfUserIsAdmin() throws Exception{
        UUID userId = UUID.randomUUID();
        UUID organizerId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();

        when(userService.getLocalUserId(any())).thenReturn(userId);
        doNothing().when(eventService).deleteEventForOrganizer(
                eq(organizerId),
                eq(eventId)
        );

        mockMvc.perform(delete(
                    "/api/v1/organizers/{organizerId}/events/{eventId}",
                    organizerId,
                    eventId
                )
                .with(oidcLogin().idToken(token ->
                        token
                            .claim("sub", UUID.randomUUID().toString())
                            .claim("email", "test@example.com")
                            .claim("name", "Test User")
                            .claim("preferred_username", "testuser")
                            .claim("given_name", "Test")
                            .claim("family_name", "User")
                ))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
            )
                .andExpect(status().isNoContent());

        verify(userService).getLocalUserId(any());
        verify(organizerAccessService).requireRole(
                userId,
                organizerId,
                Set.of(OrganizerRole.ADMIN)
        );
        verify(eventService).deleteEventForOrganizer(
                eq(organizerId),
                eq(eventId)
        );
    }
}
