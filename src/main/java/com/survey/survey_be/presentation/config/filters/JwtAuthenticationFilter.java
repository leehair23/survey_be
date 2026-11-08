package com.survey.survey_be.presentation.config.filters;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.nimbusds.jose.proc.SecurityContext;
import com.survey.survey_be.services.JwtService;

import jakarta.annotation.Nonnull;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

// Register this filter as Spring bean so it can be injected in SecurityFilterChain
@Component 
@RequiredArgsConstructor 
// Guarantee this doFilterInternal() will be fired exactly once per request
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    /**
     * Request
        │
        ├─► path contains "/auth"? ──► yes ──► pass through, done
        │
        ├─► no Authorization header
        │   or not "Bearer ..."? ──► yes ──► pass through unauthenticated
        │
        ├─► extract JWT → extract username
        │
        ├─► username != null AND no auth yet?
        │       │
        │       ├─► load UserDetails from DB
        │       ├─► isTokenValid?
        │       │       ├─► yes ──► build Authentication, set in SecurityContext
        │       │       └─► no  ──► do nothing (stays unauthenticated)
        │       └─► continue
        │
        └─► filterChain.doFilter() → next filter → controller
     */

    @Override 
    protected void doFilterInternal(
        @Nonnull HttpServletRequest req,
        @Nonnull HttpServletResponse res,
        @Nonnull FilterChain filterChain
    ) throws ServletException, IOException {
        // Skip Jwt checking if the request URL contains '/auth'
        if (req.getServletPath().contains("/auth")) {
            filterChain.doFilter(req, res);
            return;
        }
        
        String jwtToken  = resolveToken(req);
        // Extract accessToken from cookie
        if (jwtToken  == null) {
            filterChain.doFilter(req, res);
            return;
        }

        String username = jwtService.extractUsername(jwtToken);

        // This part SecurityContextHolder.getContext().getAuthentication() == null is a guard 
        // against overwritting the existing authentication (for idempotency)
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);

            if (jwtService.isTokenValid(jwtToken, userDetails)) {
                // new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities()) 
                // => Creates a fully authenticated token:
                // - principal = the UserDetails object (so @AuthenticationPrincipal UserDetails u works in controllers).
                // - credentials = null (you don't need the password once authenticated).
                // - authorities = roles/permissions used by @PreAuthorize / hasRole(...).
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(req));
                // Attaches request metadata (remote IP address, session ID) to the authentication
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        filterChain.doFilter(req, res);
    }

    private String resolveToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }

        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("accessToken".equals(cookie.getName()) && cookie.getValue() != null && !cookie.getValue().isBlank()) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }

}
