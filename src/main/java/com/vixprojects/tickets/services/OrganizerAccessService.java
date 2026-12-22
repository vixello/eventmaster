package com.vixprojects.tickets.services;

import com.vixprojects.tickets.domain.entities.OrganizerRole;

import java.nio.file.AccessDeniedException;
import java.util.Set;
import java.util.UUID;

public interface OrganizerAccessService {
    void requireRole(UUID userId, UUID organizerId, Set<OrganizerRole> allowedRoles) throws AccessDeniedException;
    void requireMembership(UUID userId, UUID organizerId);
}
