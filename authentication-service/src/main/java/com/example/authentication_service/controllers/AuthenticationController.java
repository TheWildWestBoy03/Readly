package com.example.authentication_service.controllers;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class AuthenticationController {
//    @GetMapping("/hello-admin")
//    @PreAuthorize("hasRole('client-admin')")
//    public String helloAdmin() {
//        return "Hello from Authentication Service";
//    }
//
//    @GetMapping("/hello-client")
//    @PreAuthorize("hasRole('client-client')")
//    public String helloClient() {
//        return "Hello from Authentication Service";
//    }
//
//    @GetMapping("/hello-author")
//    @PreAuthorize("hasRole('client-author')")
//    public String helloAuthor() {
//        return "Hello from Authentication Service";
//    }
}
