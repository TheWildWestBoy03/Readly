package com.example.authentication_service.controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.result.view.RedirectView;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/api/v1")
public class AuthenticationController {
    @Value("${auth.url}")
    private String authUrl;

    @Value("${jwt.auth.converter.resource-id}")
    private String realmClient;
    @Value("${token.url}")
    private String tokenUrl;

    @Value("${logout.url}")
    private String logoutUrl;

    @Value("${userinfo.url}")
    private String userinfoUrl;

    @Value("${jwks.url}")
    private String jwksUrl;

    @Value("${redirect.uri}")
    private String redirectUri;

    @GetMapping("/hello-admin")
    @PreAuthorize("hasRole('client-admin')")
    public String helloAdmin() {
        return "Hello from Authentication Service";
    }

    @GetMapping("/hello-client")
    @PreAuthorize("hasRole('client-client')")
    public String helloClient() {
        return "Hello from Authentication Service";
    }

    @GetMapping("/hello-author")
    @PreAuthorize("hasRole('client-author')")
    public String helloAuthor() {
        return "Hello from Authentication Service";
    }
}
