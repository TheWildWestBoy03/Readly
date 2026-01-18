package com.example.notifications_service.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.InetAddress;
import java.net.UnknownHostException;

@RestController
@RequestMapping("/api/v1/notifications")
public class ReplicaController {
    @GetMapping("/get-host")
    public ResponseEntity<String> getHost() {
        try {
            String host = InetAddress.getLocalHost().getHostAddress() + " " + InetAddress.getLocalHost().getHostName();
            return new ResponseEntity<>(host, HttpStatus.OK);
        } catch (UnknownHostException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.OK);
        }
    }
}
