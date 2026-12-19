
package com.skyroute.ai;

import com.skyroute.ai.entity.User;
import com.skyroute.ai.exception.EmailAlreadyExistsException;
import com.skyroute.ai.exception.InvalidCredentialsException;
import com.skyroute.ai.repository.UserRepository;
import com.skyroute.ai.service.UserService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User user;

    private final String EMAIL = "customer@test.com";
    private final String RAW_PASSWORD = "Password@123";
    private final String ENCODED_PASSWORD = "encodedPassword123";

    @BeforeEach
    void setUp() {
        user = new User();
        user.setFullName("Test Customer");
        user.setEmail(EMAIL);
        user.setPassword(RAW_PASSWORD);
    }

    @Test
    void registerUserSuccessfully() {

        when(userRepository.existsByEmail(EMAIL))
                .thenReturn(false);

        when(passwordEncoder.encode(RAW_PASSWORD))
                .thenReturn(ENCODED_PASSWORD);

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.registerUser(user);

        assertNotNull(result);
        assertEquals(EMAIL, result.getEmail());
        assertEquals(ENCODED_PASSWORD, result.getPassword());
        assertEquals("CUSTOMER", result.getRole());

        verify(passwordEncoder).encode(RAW_PASSWORD);
        verify(userRepository).save(user);
    }

    @Test
    void registerUserShouldRejectDuplicateEmail() {

        when(userRepository.existsByEmail(EMAIL))
                .thenReturn(true);

        assertThrows(
                EmailAlreadyExistsException.class,
                () -> userService.registerUser(user)
        );

        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void loginUserSuccessfully() {

        User savedUser = new User();
        savedUser.setFullName("Test Customer");
        savedUser.setEmail(EMAIL);
        savedUser.setPassword(ENCODED_PASSWORD);

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(savedUser));

        when(passwordEncoder.matches(RAW_PASSWORD, ENCODED_PASSWORD))
                .thenReturn(true);

        User result = userService.loginUser(EMAIL, RAW_PASSWORD);

        assertNotNull(result);
        assertEquals(EMAIL, result.getEmail());

        verify(passwordEncoder).matches(RAW_PASSWORD, ENCODED_PASSWORD);
    }

    @Test
    void loginUserShouldRejectUnknownEmail() {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                InvalidCredentialsException.class,
                () -> userService.loginUser(EMAIL, RAW_PASSWORD)
        );

        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    @Test
    void loginUserShouldRejectIncorrectPassword() {

        User savedUser = new User();
        savedUser.setEmail(EMAIL);
        savedUser.setPassword(ENCODED_PASSWORD);

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(savedUser));

        when(passwordEncoder.matches(RAW_PASSWORD, ENCODED_PASSWORD))
                .thenReturn(false);

        assertThrows(
                InvalidCredentialsException.class,
                () -> userService.loginUser(EMAIL, RAW_PASSWORD)
        );
    }
}
