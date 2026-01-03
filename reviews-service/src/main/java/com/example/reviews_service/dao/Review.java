package com.example.reviews_service.dao;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity(name = "review")
@Table(name = "reviews")
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column (
        name = "id",
        updatable = false
    )
    private Long id;

    @Column(name = "title", updatable = false)
    private String title;

    @Column(name = "body", updatable = false)
    private String body;

    @Column(name = "rating", updatable = false)
    private int rating;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "book_id")
    private Book book;

    public Review(String title, String body, int rating, User user, Book book) {
        this.title = title;
        this.body = body;
        this.rating = rating;
        this.user = user;
        this.book = book;
    }
}
