
package com.skyroute.ai;

import com.skyroute.ai.entity.User;
import com.skyroute.ai.exception.EmailAlreadyExistsException;
import com.skyroute.ai.exception.InvalidCredentialsException;
import com.skyroute.ai.service.JwtService;
import com.skyroute.ai.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private JwtService jwtService;

    @Test
    void registerUserSuccessfully() throws Exception {

        String request = """
                {
                    "fullName": "Test Customer",
                    "email": "test@example.com",
                    "password": "password123",
                    "phoneNumber": "9876543210"
                }
                """;

        when(userService.registerUser(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fullName").value("Test Customer"))
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.message").value("Registration successful!"));

        verify(userService).registerUser(any(User.class));
    }

    @Test
    void loginUserSuccessfully() throws Exception {

        String request = """
                {
                    "email": "test@example.com",
                    "password": "password123"
                }
                """;

        User user = new User();
        user.setFullName("Test Customer");
        user.setEmail("test@example.com");
        user.setRole("CUSTOMER");

        when(userService.loginUser("test@example.com", "password123"))
                .thenReturn(user);

        when(jwtService.generateToken(user))
                .thenReturn("test-jwt-token");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.role").value("CUSTOMER"))
                .andExpect(jsonPath("$.token").value("test-jwt-token"))
                .andExpect(jsonPath("$.message").value("Login successful!"));

        verify(userService).loginUser("test@example.com", "password123");
        verify(jwtService).generateToken(user);
    }

    @Test
    void registerUserShouldRejectDuplicateEmail() throws Exception {

        String request = """
                {
                    "fullName": "Test Customer",
                    "email": "existing@example.com",
                    "password": "password123"
                }
                """;

        when(userService.registerUser(any(User.class)))
                .thenThrow(new EmailAlreadyExistsException("Email already registered"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Email already registered"));
    }

    @Test
    void loginUserShouldRejectInvalidCredentials() throws Exception {

        String request = """
                {
                    "email": "test@example.com",
                    "password": "wrongpassword"
                }
                """;

        when(userService.loginUser("test@example.com", "wrongpassword"))
                .thenThrow(new InvalidCredentialsException("Invalid email or password"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    void registerUserShouldRejectInvalidRequest() throws Exception {

        String request = """
                {
                    "fullName": "",
                    "email": "invalid-email",
                    "password": "123"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());

        verify(userService, never()).registerUser(any(User.class));
    }
}
