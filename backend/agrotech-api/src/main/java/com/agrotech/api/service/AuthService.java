package com.agrotech.api.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.agrotech.api.dto.auth.AuthRequest;
import com.agrotech.api.dto.auth.AuthResponse;
import com.agrotech.api.dto.auth.RegisterRequest;
import com.agrotech.api.dto.auth.UserResponse;
import com.agrotech.api.entity.Role;
import com.agrotech.api.entity.User;
import com.agrotech.api.exception.BusinessException;
import com.agrotech.api.repository.UserRepository;
import com.agrotech.api.security.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessException("El correo ya esta registrado.");
        }

        User user = userRepository.save(User.builder()
                .name(request.name().trim())
                .email(email)
                .password(passwordEncoder.encode(request.password()))
                .role(Role.USER)
                .build());

        return buildAuthResponse(user);
    }

    public AuthResponse login(AuthRequest request) {
        String email = request.email().trim().toLowerCase();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password())
        );

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BusinessException("Credenciales invalidas."));

        return buildAuthResponse(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        org.springframework.security.core.userdetails.User springUser =
                new org.springframework.security.core.userdetails.User(
                        user.getEmail(),
                        user.getPassword(),
                        java.util.List.of()
                );

        return new AuthResponse(
                jwtService.generateToken(springUser),
                "Bearer",
                new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole().name())
        );
    }
}
