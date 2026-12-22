package com.vixprojects.tickets;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class AuthControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(username = "jan@kowalski.com", roles ="ATTENDEE")
    void shouldReturnCurrentUserWhenAuthenticated() throws Exception{
        mockMvc.perform(get(
                "/api/v1/auth/current-user"
        ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("jan@kowalski.com"))
                .andExpect(jsonPath("$.roles[0]").value("ROLE_ATTENDEE"));
    }

    @Test
    void shouldReturn401WhenUnauthenticated() throws Exception{
        mockMvc.perform(get(
                "/api/v1/auth/current-user"
        )).andExpect(status().isUnauthorized());
    }
}

