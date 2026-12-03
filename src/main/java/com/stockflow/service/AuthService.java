package com.stockflow.service;

import com.stockflow.dto.LoginRequestDto;
import com.stockflow.dto.LoginResponseDto;
import com.stockflow.model.User;
import com.stockflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public LoginResponseDto login(LoginRequestDto request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid username or password");
        }

        return LoginResponseDto.builder()
                .message("Login successful. Use HTTP Basic Auth for subsequent API requests.")
                .username(user.getUsername())
                .role(user.getRole().name())
                .build();
    }
}
