package com.vixprojects.tickets.domain.controllers;

import com.vixprojects.tickets.domain.dtos.TicketValidationRequestDto;
import com.vixprojects.tickets.domain.dtos.TicketValidationResponseDto;
import com.vixprojects.tickets.domain.entities.OrganizerRole;
import com.vixprojects.tickets.domain.entities.TicketValidation;
import com.vixprojects.tickets.domain.entities.TicketValidationMethod;
import com.vixprojects.tickets.domain.mappers.TicketValidationMapper;
import com.vixprojects.tickets.services.EventStaffAccessService;
import com.vixprojects.tickets.services.OrganizerAccessService;
import com.vixprojects.tickets.services.TicketValidationService;
import com.vixprojects.tickets.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.nio.file.AccessDeniedException;
import java.util.UUID;

@Controller
@RequestMapping("/api/v1/organizers/{organizerId}/events/{eventId}/ticket-validation")
@RequiredArgsConstructor
public class TicketValidationController {
    private final TicketValidationService ticketValidationService;
    private final TicketValidationMapper ticketValidationMapper;
    private final UserService userService;
    private final EventStaffAccessService eventStaffAccessService;

    @PostMapping
    public ResponseEntity<TicketValidationResponseDto> validateTicket(
            @AuthenticationPrincipal OidcUser oidcUser,
            @PathVariable UUID organizerId,
            @PathVariable UUID eventId,
            @RequestBody TicketValidationRequestDto ticketValidationRequestDto
            ) throws AccessDeniedException {

        UUID userId = userService.getLocalUserId(oidcUser);

        eventStaffAccessService.requireTicketValidationAccess(
                userId,
                organizerId,
                eventId
        );
        TicketValidationMethod method = ticketValidationRequestDto.getMethod();
        TicketValidation ticketValidation;

        if(TicketValidationMethod.MANUAL.equals(method)){
            ticketValidation = ticketValidationService.validateTicketManually(
                    ticketValidationRequestDto.getId()
            );
        }
        else{
            ticketValidation = ticketValidationService.validateTicketByQrCode(
                    ticketValidationRequestDto.getId()
            );
        }
        return ResponseEntity.ok(ticketValidationMapper.toTicketValidationResponseDto(ticketValidation));
    }
}
