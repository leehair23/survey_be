package com.survey.survey_be.services;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.survey.survey_be.entities.Role;
import com.survey.survey_be.entities.User;
import com.survey.survey_be.presentation.rest.dto.request.RegisterRequest;
import com.survey.survey_be.presentation.rest.dto.request.SignInRequest;
import com.survey.survey_be.presentation.rest.dto.response.AuthenticationResponse;
import com.survey.survey_be.presentation.rest.exceptions.AccountIsLockedException;
import com.survey.survey_be.presentation.rest.exceptions.EmailAlreadyExistsException;
import com.survey.survey_be.presentation.rest.exceptions.ResourceNotFound;
import com.survey.survey_be.presentation.rest.exceptions.UsernameAlreadyExistsException;
import com.survey.survey_be.repositories.RoleRepository;
import com.survey.survey_be.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RoleRepository roleRepository;

    public AuthenticationResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new EmailAlreadyExistsException("Email already exists");
        }

        if (userRepository.existsByUsername(req.getUsername())) {
            throw new UsernameAlreadyExistsException("Username already exists");
        }

       // 1. Fetch the default role from the database
        Role userRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new RuntimeException("Error: Role 'USER' not found in database."));

        User registeredUser = User.builder()
                .email(req.getEmail())
                .username(req.getUsername())
                .password(passwordEncoder.encode(req.getPassword()))
                .role(userRole)
                .failedLoginAttempts(0)
                .build();
        userRepository.save(registeredUser);
        return generateAuthResponse(registeredUser);
    }

    public AuthenticationResponse signin(SignInRequest req) {
        var user = userRepository.findByUsername(req.getUsername())
            .orElseThrow(() -> new ResourceNotFound("Username", "No account found with username: " + req.getUsername()));
    
        if(user.getLockTime() != null && user.getLockTime().isAfter(LocalDateTime.now())) {
            throw new AccountIsLockedException("Account is locked, please retry after 10 mins");
        }

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            user.setFailedLoginAttempts(user.getFailedLoginAttempts() + 1);

            if (user.getFailedLoginAttempts() >= 5) {
                user.setLockTime(LocalDateTime.now().plusMinutes(10));
                user.setFailedLoginAttempts(0);
                userRepository.save(user);
                throw new AccountIsLockedException("You have signed in unsuccessfully for more than 5 times. Account will be locked for 10 mins.");
            }

            userRepository.save(user);
            throw new BadCredentialsException("Wrong password");
        }

        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                req.getUsername(),
                req.getPassword()
            )
        );
        
        if (user.getFailedLoginAttempts() > 0 || user.getLockTime() != null) {
            user.setFailedLoginAttempts(0);
            user.setLockTime(null);
            userRepository.save(user);
        }
        return generateAuthResponse(user);

    }

    private Map<String, Object> getExtractClaimsFromUser(User user) { 
        Map<String, Object> extractedClaims = new HashMap<>();
        extractedClaims.put("userId", user.getId().toString());
        extractedClaims.put("username", user.getUsername());
        extractedClaims.put("role", user.getRole().getName());
        extractedClaims.put("email", user.getEmail());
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
