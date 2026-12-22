
package com.vixprojects.tickets;

import com.vixprojects.tickets.domain.entities.User;
import com.vixprojects.tickets.repositories.UserRepository;
import com.vixprojects.tickets.services.impl.UserProvisioningServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class UserProvisioningServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserProvisioningServiceImpl userProvisioningService;

    @Test
    void shouldReturnExistingUser() {
        OidcUser oidcUser = mock(OidcUser.class);
        User existingUser = new User();

        when(oidcUser.getSubject()).thenReturn("keycloak-123");

        when(userRepository.findByKeycloakId("keycloak-123"))
                .thenReturn(Optional.of(existingUser));

        User result = userProvisioningService.provision(oidcUser);

        assertSame(existingUser, result);

        verify(userRepository).findByKeycloakId("keycloak-123");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldCreateUserIfUserDoesNotExist() {
        OidcUser oidcUser = mock(OidcUser.class);

        when(oidcUser.getSubject()).thenReturn("keycloak-123");
        when(oidcUser.getEmail()).thenReturn("test@example.com");
        when(oidcUser.getPreferredUsername()).thenReturn("testuser");

        when(userRepository.findByKeycloakId("keycloak-123"))
                .thenReturn(Optional.empty());

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = userProvisioningService.provision(oidcUser);

        assertEquals("keycloak-123", result.getKeycloakId());
        assertEquals("test@example.com", result.getEmail());
        assertEquals("testuser", result.getName());
        assertNotNull(result.getId());

        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenSubjectIsMissing() {
        OidcUser oidcUser = mock(OidcUser.class);

        when(oidcUser.getSubject()).thenReturn(null);

        assertThrows(
                IllegalStateException.class,
                () -> userProvisioningService.provision(oidcUser)
        );

        verifyNoInteractions(userRepository);
    }

    @Test
    void shouldThrowExceptionWhenEmailIsMissing() {
        OidcUser oidcUser = mock(OidcUser.class);

        when(oidcUser.getSubject()).thenReturn("keycloak-123");
        when(oidcUser.getEmail()).thenReturn(null);

        when(userRepository.findByKeycloakId("keycloak-123"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalStateException.class,
                () -> userProvisioningService.provision(oidcUser)
        );

        verify(userRepository, never()).save(any(User.class));
    }
}
