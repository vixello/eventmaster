package com.vixprojects.tickets.services;

import com.vixprojects.tickets.domain.entities.User;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

public interface UserProvisioningService {
    public User provision(OidcUser oidcUser);
}
