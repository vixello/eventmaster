package com.vixprojects.tickets.domain.controllers;

import com.vixprojects.tickets.domain.dtos.PurchaseTicketTypeCartRequestDto;
import com.vixprojects.tickets.domain.dtos.PurchaseTicketResponseDto;
import com.vixprojects.tickets.domain.mappers.TicketMapper;
import com.vixprojects.tickets.services.TicketTypeService;
import com.vixprojects.tickets.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/v1/events/{eventId}/ticket-types")
public class TicketTypeController {
    private final TicketTypeService ticketTypeService;
    private final TicketMapper ticketMapper;
    private final UserService userService;

    @PostMapping(path = "/purchases")
    public ResponseEntity<List<PurchaseTicketResponseDto>> purchaseTicket(
            @AuthenticationPrincipal OidcUser oidcUser,
            @Valid @RequestBody PurchaseTicketTypeCartRequestDto requestDto
            ){

        UUID userId = userService.getLocalUserId(oidcUser);

        List<PurchaseTicketResponseDto> tickets = ticketTypeService.purchaseTicketsCart(userId, requestDto)
                .stream().map(ticketMapper::toPurchaseTicketResponseDto)
                .toList();


        return new ResponseEntity<>(tickets, HttpStatus.CREATED);
    }
}
