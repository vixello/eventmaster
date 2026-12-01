package com.vixello.tickets;

import com.vixello.tickets.domain.CreateEventRequest;
import com.vixello.tickets.domain.dtos.CreateEventRequestDto;
import com.vixello.tickets.domain.dtos.CreateTicketTypeRequestDto;
import com.vixello.tickets.domain.entities.*;
import com.vixello.tickets.services.EventService;
import com.vixello.tickets.services.OrganizerAccessService;
import com.vixello.tickets.services.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

        CreateEventRequestDto createRequest = new CreateEventRequestDto();
        createRequest.setName("Test Event");
        createRequest.setVenue("Warsaw Stadium");
        LocalDateTime start = LocalDateTime.of(2027, 6, 15, 18, 0);
        LocalDateTime end = LocalDateTime.of(2027, 6, 15, 22, 0);

        createRequest.setStart(start);
        createRequest.setEnd(end);
        createRequest.setSaleEnd(LocalDateTime.now());
        createRequest.setSaleEnd(start.minusHours(1));
        createRequest.setStatus(EventStatusEnum.PUBLISHED);
        CreateTicketTypeRequestDto ticketType = new CreateTicketTypeRequestDto();
        ticketType.setName("Standard");
        ticketType.setPrice(new Double("50.00"));
        ticketType.setTotalAvailable(100);

        createRequest.setTicketTypes(List.of(ticketType));

        String requestBody = objectMapper.writeValueAsString(createRequest);

        when(userService.getLocalUserId(any()))
                .thenReturn(userId);

        // Mock EventService response

        Event createdEvent = new Event();
        createdEvent.setId(UUID.randomUUID());
        createdEvent.setName("Test Event");
        createdEvent.setVenue("Warsaw Stadium");
        createdEvent.setStart(start);
        createdEvent.setEnd(end);
        createdEvent.setSaleStart(LocalDateTime.now());
        createdEvent.setSaleEnd(start.minusHours(1));
        createdEvent.setStatus(EventStatusEnum.PUBLISHED);

        when(eventService.createEvent(
                eq(organizerId),
                any(CreateEventRequest.class)
        )).thenReturn(createdEvent);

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
                .andExpect(status().isCreated());

        // Assert - verify interactions

        verify(userService).getLocalUserId(any());

        verify(organizerAccessService).requireRole(
                eq(userId),
                eq(organizerId),
                eq(Set.of(OrganizerRole.ADMIN, OrganizerRole.EDITOR))
        );
    }
}
