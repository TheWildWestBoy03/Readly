package com.example.reviews_service.dao;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Data
@RequiredArgsConstructor
@Entity(name = "user")
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column (
        name = "id",
        updatable = false
    )
    private Long id;

    @Column (
            name="keycloak_id",
            updatable = false,
            nullable = false,
            unique = true
    )
    private String keycloakId;

    @Column (
            name = "username",
            updatable = true,
            nullable = false,
            unique = true
    )
    private String username;

    @Column (
            name = "email",
            updatable = false,
            nullable = false,
            unique = true
    )
    private String email;

    @Column (
            name = "preferred_username",
            updatable = true,
            nullable = false,
            unique = true
    )
    private String preferredUsername;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
    private List<Review> reviewsList = new ArrayList<>();
    
    public User(String keycloakId, String username, String email, String preferredUsername) {
        this.keycloakId = keycloakId;
        this.username = username;
        this.email = email;
        this.preferredUsername = preferredUsername;
    }
}
