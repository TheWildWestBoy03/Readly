package com.example.reviews_service.dao;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Data
@Entity
@Table(name = "books")
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(
            name = "id",
            updatable = false)
    private Long id;

    @Column (
            name = "title",
            unique = true,
            columnDefinition = "TEXT"
    )
    private String title;

    @Column (
            name = "author",
            columnDefinition = "TEXT"
    )
    private String author;

    @Column (
            name = "cover",
            unique = true,
            columnDefinition = "TEXT"
    )
    private String cover;

    @ElementCollection
    private List<String> genres;

    @Column (
            name = "first_publish_year"
    )
    private Integer first_publish_year;

    @OneToMany
    private List<Review> reviews;

    public Book(String title, String author, String cover, List<String> genres, Integer first_publish_year) {
        this.title = title;
        this.author = author;
        this.cover = cover;
        this.genres = genres;
        this.first_publish_year = first_publish_year;
    }

    public Book() {

    }

    @Override
    public String toString() {
        return "Book{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", cover='" + cover + '\'' +
                ", genres=" + genres +
                ", first_publish_year=" + first_publish_year +
                '}';
    }
}
