package com.vixprojects.tickets.config;

import com.vixprojects.tickets.services.UserProvisioningService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class UserProvisioningSuccessHandler implements AuthenticationSuccessHandler {
    private final UserProvisioningService userProvisioningService;
    private final SavedRequestAwareAuthenticationSuccessHandler delegate =
            new SavedRequestAwareAuthenticationSuccessHandler();

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication)
            throws IOException, ServletException {
        if(!(authentication.getPrincipal() instanceof OidcUser oidcUser)){
            throw new IllegalStateException("Expected OIDC user");
        }
        userProvisioningService.provision(oidcUser);
        delegate.onAuthenticationSuccess(request, response, authentication);
    }
}
