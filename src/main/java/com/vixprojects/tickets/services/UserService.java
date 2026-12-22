package com.vixprojects.tickets.services;

import com.vixprojects.tickets.domain.entities.OrganizerMembership;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import java.util.UUID;

public interface UserService {
    UUID getLocalUserId(OidcUser oidcUser);
    Page<OrganizerMembership> getActiveUserOrganizerMemberships(OidcUser oidcUser, Pageable pageable);
}
