package com.vixello.tickets.domain.controllers;

import com.vixello.tickets.domain.dtos.ListOrganizerMembershipOrganizerResponseDto;
import com.vixello.tickets.domain.dtos.ListOrganizerMembershipResponseDto;
import com.vixello.tickets.domain.mappers.OrganizerMembershipMapper;
import com.vixello.tickets.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/v1/organizers")
@RequiredArgsConstructor
public class OrganizerMembershipController {
    private final UserService userService;
    private final OrganizerMembershipMapper organizerMembershipMapper;

    @GetMapping("/my")
    public ResponseEntity<Page<ListOrganizerMembershipResponseDto>> listActiveOrganizerMembershipsByUser(
            @AuthenticationPrincipal OidcUser oidcUser,
            Pageable pageable
    ){
        return ResponseEntity.ok(userService.getActiveUserOrganizerMemberships(oidcUser, pageable)
                .map(organizerMembershipMapper::toDto));
    }
}
