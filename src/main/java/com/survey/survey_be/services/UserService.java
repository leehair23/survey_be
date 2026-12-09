package com.survey.survey_be.services;

import com.survey.survey_be.presentation.rest.dto.mapper.UserMapper;

import java.util.HashMap;
import java.util.Map;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.survey.survey_be.entities.User;
import com.survey.survey_be.presentation.rest.dto.request.UserUpdateRequest;
import com.survey.survey_be.presentation.rest.dto.response.AuthenticationResponse;
import com.survey.survey_be.presentation.rest.dto.response.UserResponse;
import com.survey.survey_be.presentation.rest.exceptions.EmailAlreadyExistsException;
import com.survey.survey_be.presentation.rest.exceptions.UsernameAlreadyExistsException;
import com.survey.survey_be.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class UserService implements UserDetailsService {
    private final UserRepository userRepository;
    private final JwtService jwtService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // We can just return the user directly because of the UserDetailService implementation 
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));
    }

    @Transactional 
    public AuthenticationResponse updateProfile(User currentUser, UserUpdateRequest req) {
        // Check if username already exists 
        if (!currentUser.getUsername().equals(req.getUsername()) 
            && userRepository.existsByUsername(req.getUsername())
        ) {
            throw new UsernameAlreadyExistsException("Username is already taken");
        }

        // Check if email already exists 
        if (!currentUser.getEmail().equals(req.getEmail()) 
            && userRepository.existsByEmail(req.getEmail())
        ) {
            throw new EmailAlreadyExistsException("Email is already registered");
        }

        currentUser.setUsername(req.getUsername());
        currentUser.setEmail(req.getEmail());

        User updatedUser = userRepository.save(currentUser);
        var accessToken = jwtService.generateToken(getExtractClaimsFromUser(updatedUser), updatedUser);
        var refreshToken = jwtService.generateRefreshToken(updatedUser);

        return AuthenticationResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Transactional
    public void deleteProfile(User currentUser) {
        // This will delete the user. Because of ON DELETE RESTRICT in your vote table,
        // if the user has votes, the DB will throw an exception. 
        // For a soft-delete, you would add a 'deleted_at' column to User instead.
        userRepository.delete(currentUser);
    }

    private Map<String, Object> getExtractClaimsFromUser(User user) { 
        Map<String, Object> extractedClaims = new HashMap<>();
        extractedClaims.put("userId", user.getId().toString());
        extractedClaims.put("username", user.getUsername());
        extractedClaims.put("role", user.getRole().getName());
        extractedClaims.put("email", user.getEmail());
        return extractedClaims;
    }
}
