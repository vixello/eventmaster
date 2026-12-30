package com.vixprojects.tickets;

import com.vixprojects.tickets.services.EventService;
import com.vixprojects.tickets.services.OrganizerAccessService;
import com.vixprojects.tickets.services.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class SecurityConfigTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private OrganizerAccessService organizerAccessService;

    @MockitoBean
    private EventService eventService;

    @Test
    void shouldReturn401WhenUserIsNotAuthenticated() throws Exception{
        mockMvc.perform(get("/api/v1/auth/current-user"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldAllowAuthenticatedUserToAccessOrganizerEndpoint() throws Exception {
        UUID organizerId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        when(userService.getLocalUserId(any(OidcUser.class)))
                .thenReturn(userId);

        when(eventService.listEventForOrganizer(eq(organizerId), any(Pageable.class)))
                .thenReturn(Page.empty());

        mockMvc.perform(get("/api/v1/organizers/{organizerId}/events", organizerId)
                        .with(oidcLogin()))
                .andExpect(status().isOk());

        verify(userService).getLocalUserId(any(OidcUser.class));
        verify(organizerAccessService).requireMembership(userId, organizerId);
        verify(eventService).listEventForOrganizer(eq(organizerId), any(Pageable.class));
    }

    @Test
    void shouldNotAllowUnauthenticatedUserToAccessOrganizerEndpoint() throws Exception {
        UUID organizerId = UUID.randomUUID();

        mockMvc.perform(get("/api/v1/organizers/{organizerId}/events", organizerId))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(userService);
        verifyNoInteractions(organizerAccessService);
        verifyNoInteractions(eventService);
    }
}
