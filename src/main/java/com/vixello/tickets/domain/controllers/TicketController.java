package com.vixello.tickets.domain.controllers;

import com.vixello.tickets.domain.dtos.GetTicketResponseDto;
import com.vixello.tickets.domain.dtos.ListTicketResponseDto;
import com.vixello.tickets.domain.mappers.TicketMapper;
import com.vixello.tickets.services.QrCodeService;
import com.vixello.tickets.services.TicketService;
import com.vixello.tickets.services.UserService;
import com.vixello.tickets.util.UserUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(path="/api/v1/tickets")
@RequiredArgsConstructor
public class TicketController {
    private final TicketService ticketService;
    private final TicketMapper ticketMapper;
    private final QrCodeService qrCodeService;
    private final UserService userService;

    @GetMapping
    public Page<ListTicketResponseDto> listTickets(
            @AuthenticationPrincipal OidcUser oidcUser,
            Pageable pageable
            ){
        UUID userId = userService.getLocalUserId(oidcUser);

        return ticketService.listTicketsForUser(userId, pageable)
                            .map(ticketMapper::toListTicketResponseDto);
    }

    @GetMapping("/{ticketId}")
    public ResponseEntity<GetTicketResponseDto> getTicket(
            @AuthenticationPrincipal OidcUser oidcUser,
            @PathVariable UUID ticketId
    ){
        UUID userId = userService.getLocalUserId(oidcUser);

        return ticketService.getTicketForUser(ticketId, userId)
                .map(ticketMapper::toGetTicketResponseDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());

    }

    @GetMapping("/{ticketId}/qr-codes")
    public ResponseEntity<byte[]> getTicketQrCode(
            @AuthenticationPrincipal OidcUser oidcUser,
            @PathVariable UUID ticketId
    ){
        UUID userId = userService.getLocalUserId(oidcUser);
        byte[] qrCodeImageForUserAndTicket = qrCodeService.getQrCodeImageForUserAndTicket(userId, ticketId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_PNG);
        headers.setContentLength(qrCodeImageForUserAndTicket.length);

        return ResponseEntity.ok().headers(headers).body(qrCodeImageForUserAndTicket);
    }
}
