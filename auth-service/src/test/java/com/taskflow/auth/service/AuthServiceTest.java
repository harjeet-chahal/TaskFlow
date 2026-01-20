package com.taskflow.auth.service;

import com.taskflow.auth.api.dto.AuthResponse;
import com.taskflow.auth.api.dto.LoginRequest;
import com.taskflow.auth.api.dto.RegisterRequest;
import com.taskflow.auth.domain.Role;
import com.taskflow.auth.domain.User;
import com.taskflow.auth.infrastructure.AuthRepository;
import com.taskflow.auth.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthRepository authRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtUtil jwtUtil;
    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_ShouldReturnToken() {
        RegisterRequest request = RegisterRequest.builder()
                .email("test@example.com")
                .password("password")
                .build();
        User user = User.builder().email("test@example.com").role(Role.USER).build();

        when(passwordEncoder.encode(request.getPassword())).thenReturn("encodedPassword");
        when(authRepository.save(any(User.class))).thenReturn(user);
        when(jwtUtil.generateToken(any(), any(User.class))).thenReturn("jwt-token");

        AuthResponse response = authService.register(request);

        assertThat(response.getToken()).isEqualTo("jwt-token");
        verify(authRepository).save(any(User.class));
    }

    @Test
    void login_ShouldReturnToken() {
        LoginRequest request = LoginRequest.builder()
                .email("test@example.com")
                .password("password")
                .build();
        User user = User.builder().email("test@example.com").role(Role.USER).build();

        when(authRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(user));
        when(jwtUtil.generateToken(any(), any(User.class))).thenReturn("jwt-token");

        AuthResponse response = authService.login(request);

        assertThat(response.getToken()).isEqualTo("jwt-token");
        verify(authenticationManager).authenticate(any());
    }
}
