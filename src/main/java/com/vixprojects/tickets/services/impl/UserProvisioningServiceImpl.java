package com.vixprojects.tickets.services.impl;

import com.vixprojects.tickets.domain.entities.User;
import com.vixprojects.tickets.repositories.UserRepository;
import com.vixprojects.tickets.services.UserProvisioningService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserProvisioningServiceImpl implements UserProvisioningService {
    private final UserRepository userRepository;

    @Override
    public User provision(OidcUser oidcUser) {
        String keycloakId = oidcUser.getSubject();

        if(keycloakId == null || keycloakId.isBlank()){
            throw new IllegalStateException("OIDC subject is missing");
        }

        return userRepository.findByKeycloakId(keycloakId)
                .orElseGet(() -> createUser(oidcUser, keycloakId));
    }

    private User createUser(OidcUser oidcUser, String keycloakId) {
        String email = oidcUser.getEmail();

        if (email == null || email.isBlank()) {
            throw new IllegalStateException("Email claim is required");
        }

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setKeycloakId(keycloakId);
        user.setEmail(email);
        user.setName(oidcUser.getPreferredUsername());

        return userRepository.save(user);
    }
}
