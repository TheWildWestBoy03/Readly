package com.example.authentication_service.controllers;

import com.example.authentication_service.dao.User;
import com.example.authentication_service.repositories.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.net.ssl.SSLEngineResult;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthenticationController {
    private final UserRepository userRepository;

    public AuthenticationController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/save-user")
    public ResponseEntity<String> saveUser(@AuthenticationPrincipal Jwt jwt) {
        System.out.println(jwt);
        String keycloakId = jwt.getSubject();
        String email = jwt.getClaimAsString("email");
        String preferredUsername = jwt.getClaimAsString("preferred_username");
        String username = jwt.getClaimAsString("preferred_username");

        User user = new User(keycloakId, username, email, preferredUsername);

        if (!this.userRepository.findByEmail(email).isEmpty()) {
            return new ResponseEntity<>("User already exists", HttpStatus.CONFLICT);
        }

        this.userRepository.save(user);
        return new ResponseEntity<>("ok", HttpStatus.OK);
    }
}
