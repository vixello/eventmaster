package com.vixello.tickets.services;

import com.vixello.tickets.domain.entities.User;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

public interface UserProvisioningService {
    public User provision(OidcUser oidcUser);
}
