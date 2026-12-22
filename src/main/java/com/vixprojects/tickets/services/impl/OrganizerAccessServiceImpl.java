package com.vixprojects.tickets.services.impl;

import com.vixprojects.tickets.domain.entities.MembershipStatus;
import com.vixprojects.tickets.domain.entities.OrganizerRole;
import com.vixprojects.tickets.repositories.OrganizerMembershipRepository;
import com.vixprojects.tickets.services.OrganizerAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import org.springframework.security.access.AccessDeniedException;

import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrganizerAccessServiceImpl implements OrganizerAccessService {
    private final OrganizerMembershipRepository organizerMembershipRepository;

    @Override
    public void requireRole(
            UUID userId,
            UUID organizerId,
            Set<OrganizerRole> allowedRoles
    ) {
        boolean hasAccess =
                organizerMembershipRepository
                        .existsByUser_IdAndOrganizer_IdAndStatusAndRoleIn(
                                userId,
                                organizerId,
                                MembershipStatus.ACTIVE,
                                allowedRoles
                        );

        if (!hasAccess) {
            throw new AccessDeniedException(
                    "You do not have permission to access this organization"
            );
        }
    }
    @Override
    public void requireMembership(UUID userId, UUID organizerId) {
        requireRole(
                userId,
                organizerId,
                EnumSet.allOf(OrganizerRole.class)
        );
    }
}
