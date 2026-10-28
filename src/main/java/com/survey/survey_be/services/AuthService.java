package com.survey.survey_be.services;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.survey.survey_be.entities.Role;
import com.survey.survey_be.entities.User;
import com.survey.survey_be.presentation.rest.dto.request.RegisterRequest;
import com.survey.survey_be.presentation.rest.dto.response.AuthenticationResponse;
import com.survey.survey_be.presentation.rest.dto.response.RegisterResponse;
import com.survey.survey_be.repositories.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service 
@RequiredArgsConstructor 
@Slf4j 
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthenticationResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new UsernameNotFoundException("Email already in use");
        }

        if (userRepository.existsByUsername(req.getUsername())) {
            throw new UsernameNotFoundException("Username already in use");
        }

        User registeredUser = User.builder()
                .email(req.getEmail())
                .username(req.getUsername())
                .password(passwordEncoder.encode(req.getPassword()))
                .role(Role.USER)
                .failedLoginAttempts(0)
                .build();
        userRepository.save(registeredUser);
        return generateAuthResponse(registeredUser);
    }

    private Map<String, Object> getExtractClaimsFromUser(User user) { 
        Map<String, Object> extractedClaims = new HashMap<>();
        extractedClaims.put("userId", user.getId());
        extractedClaims.put("username", user.getUsername());
        extractedClaims.put("role", user.getRole().name());
        return extractedClaims;

    }

    private AuthenticationResponse generateAuthResponse(User user) {
        var accessToken = jwtService.generateToken(getExtractClaimsFromUser(user), user);
        var refreshToken = jwtService.generateRefreshToken(user);
        return AuthenticationResponse.builder()
            .accessToken(accessToken)
            .refreshToken(refreshToken)
            .build();
    }


} 
