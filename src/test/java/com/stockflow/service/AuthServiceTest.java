package com.stockflow.service;

import com.stockflow.dto.LoginRequestDto;
import com.stockflow.dto.LoginResponseDto;
import com.stockflow.model.Role;
import com.stockflow.model.User;
import com.stockflow.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .username("owner")
                .password("$2a$10$encodedPassword")
                .role(Role.OWNER)
                .build();
    }

    @Test
    void login_successfulWithCorrectCredentials() {
        LoginRequestDto request = LoginRequestDto.builder()
                .username("owner")
                .password("password")
                .build();

        when(userRepository.findByUsername("owner")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", user.getPassword())).thenReturn(true);

        LoginResponseDto response = authService.login(request);

        assertThat(response).isNotNull();
        assertThat(response.getUsername()).isEqualTo("owner");
        assertThat(response.getRole()).isEqualTo("OWNER");
        assertThat(response.getMessage()).contains("Login successful");
    }

    @Test
    void login_failsWhenUserNotFound() {
        LoginRequestDto request = LoginRequestDto.builder()
                .username("nonexistent")
                .password("password")
                .build();

        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessageContaining("Invalid username or password");
    }

    @Test
    void login_failsWhenPasswordIncorrect() {
        LoginRequestDto request = LoginRequestDto.builder()
                .username("owner")
                .password("wrongpassword")
                .build();

        when(userRepository.findByUsername("owner")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongpassword", user.getPassword())).thenReturn(false);

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessageContaining("Invalid username or password");
    }
}
