package com.epam.finaltask.auth;

import com.epam.finaltask.service.LocalizationService;
import com.epam.finaltask.token.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationService {

    private static final Logger log = LoggerFactory.getLogger(AuthenticationService.class);

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final LocalizationService localizationService;

    public AuthenticationService(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            LocalizationService localizationService
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.localizationService = localizationService;
    }

    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String token = jwtService.generateToken(userDetails);

            log.info("User '{}' authenticated successfully", userDetails.getUsername());
            return new AuthenticationResponse(
                    token,
                    "Bearer",
                    jwtService.getExpiration(),
                    userDetails.getUsername()
            );
        } catch (AuthenticationException exception) {
            log.warn("Authentication failed for user '{}'", request.getUsername());
            throw new BadCredentialsException(localizationService.getMessage("auth.invalid.credentials"));
        }
    }
}
