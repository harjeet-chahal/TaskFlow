package com.taskflow.auth.service;

import com.taskflow.auth.api.dto.AuthResponse;
import com.taskflow.auth.api.dto.LoginRequest;
import com.taskflow.auth.api.dto.RegisterRequest;
import com.taskflow.auth.domain.Role;
import com.taskflow.auth.domain.User;
import com.taskflow.auth.infrastructure.AuthRepository;
import com.taskflow.auth.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthRepository authRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public AuthResponse register(RegisterRequest request) {
        var user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.USER)
                .build();
        
        authRepository.save(user);
        var claims = new java.util.HashMap<String, Object>();
        claims.put("userId", user.getId());
        claims.put("role", user.getRole());
        var jwtToken = jwtUtil.generateToken(claims, user);
        
        return AuthResponse.builder()
                .token(jwtToken)
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        var user = authRepository.findByEmail(request.getEmail())
                .orElseThrow();
        var claims = new java.util.HashMap<String, Object>();
        claims.put("userId", user.getId());
        claims.put("role", user.getRole());
        var jwtToken = jwtUtil.generateToken(claims, user);
        
        return AuthResponse.builder()
                .token(jwtToken)
                .build();
    }
}
