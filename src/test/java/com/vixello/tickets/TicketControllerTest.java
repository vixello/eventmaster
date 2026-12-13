package com.vixello.tickets;

import com.vixello.tickets.domain.dtos.ListTicketResponseDto;
import com.vixello.tickets.domain.dtos.ListTicketTicketTypeResponseDto;
import com.vixello.tickets.domain.dtos.ListTicketTypeEventDetailsResponseDto;
import com.vixello.tickets.domain.entities.EventStatusEnum;
import com.vixello.tickets.domain.entities.Ticket;
import com.vixello.tickets.domain.entities.TicketStatusEnum;
import com.vixello.tickets.services.QrCodeService;
import com.vixello.tickets.services.TicketService;
import com.vixello.tickets.services.UserService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class TicketControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TicketService ticketService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private QrCodeService qrCodeService;

    @Test
    void shouldReturnListOfTicketsForUser() throws Exception{
        UUID userId = UUID.randomUUID();

        Ticket ticket1 = new Ticket();
        ticket1.setId(UUID.randomUUID());
        ticket1.setStatus(TicketStatusEnum.PURCHASED);

        Ticket ticket2 = new Ticket();
        ticket2.setId(UUID.randomUUID());
        ticket2.setStatus(TicketStatusEnum.PURCHASED);

        Page<Ticket> tickets = new PageImpl<>(
                List.of(ticket1, ticket2),
                PageRequest.of(0, 10),
                2
        );

        when(ticketService.listTicketsForUser(eq(userId), any(Pageable.class)))
                .thenReturn(tickets);

        when(userService.getLocalUserId(any()))
                .thenReturn(userId);

        mockMvc.perform(get(
                "/api/v1/tickets"
                        ).with(oidcLogin().idToken(token -> token
                            .claim("sub", UUID.randomUUID())
                            .claim("email", "test@example.com")
                            .claim("name", "Test User")
                            .claim("preferred_username", "testuser")
                            .claim("given_name", "Test")
                            .claim("family_name", "User")
                            )
                        )
                    .param("page", "0")
                    .param("size", "10")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].id").value(ticket1.getId().toString()))
                .andExpect(jsonPath("$.content[0].status").value("PURCHASED"))
                .andExpect(jsonPath("$.content[1].id").value(ticket2.getId().toString()))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(10));

        verify(userService).getLocalUserId(any());

        ArgumentCaptor<Pageable> pageableArgumentCaptor =
                ArgumentCaptor.forClass(Pageable.class);

        verify(ticketService).listTicketsForUser(
                eq(userId),
                pageableArgumentCaptor.capture()
        );

        assertEquals(0, pageableArgumentCaptor.getValue().getPageNumber());
        assertEquals(10, pageableArgumentCaptor.getValue().getPageSize());
    }

    @Test
    public void shouldReturnTicketForUser() throws Exception{
        UUID userId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();

        Ticket ticket1 = new Ticket();
        ticket1.setId(ticketId);
        ticket1.setStatus(TicketStatusEnum.PURCHASED);

        when(userService.getLocalUserId(any()))
                .thenReturn(userId);

        when(ticketService.getTicketForUser(eq(ticketId), eq(userId)))
                .thenReturn(Optional.of(ticket1));

        mockMvc.perform(get(
                "/api/v1/tickets/{ticketId}",
                ticketId
                ).with(oidcLogin().idToken(token -> token
                                .claim("sub", UUID.randomUUID())
                                .claim("email", "test@example.com")
                                .claim("name", "Test User")
                                .claim("preferred_username", "testuser")
                                .claim("given_name", "Test")
                                .claim("family_name", "User")
                        )
                )
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ticketId.toString()))
                .andExpect(jsonPath("$.status").value(ticket1.getStatus().toString()));

        verify(userService).getLocalUserId(any());
        verify(ticketService).getTicketForUser(eq(ticketId), eq(userId));
    }

    @Test
    public void  shouldReturnTicketQrCodeForUser() throws Exception{
        UUID userId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();

        byte[] qrCodeImageForUserAndTicket = java.util.Base64.getDecoder().decode(
                "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg=="
        );

        when(userService.getLocalUserId(any(OidcUser.class)))
                .thenReturn(userId);

        when(qrCodeService.getQrCodeImageForUserAndTicket(userId, ticketId))
                .thenReturn(qrCodeImageForUserAndTicket);

        mockMvc.perform(get(
                "/api/v1/tickets/{ticketId}/qr-codes",
                ticketId
                ).with(oidcLogin().idToken(token -> token
                        .claim("sub", UUID.randomUUID())
                        .claim("email", "test@example.com")
                        .claim("name", "Test User")
                        .claim("preferred_username", "testuser")
                        .claim("given_name", "Test")
                        .claim("family_name", "User")
                    )
                )
        )
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andExpect(content().bytes(qrCodeImageForUserAndTicket))
                .andExpect(header().string(HttpHeaders.CONTENT_LENGTH,
                        String.valueOf(qrCodeImageForUserAndTicket.length)));

        verify(userService).getLocalUserId(any(OidcUser.class));
        verify(qrCodeService).getQrCodeImageForUserAndTicket(userId, ticketId); }
}

