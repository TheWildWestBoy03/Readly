package com.example.reviews_service.dao;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.ArrayList;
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

    @Column (
            name = "genre",
            columnDefinition = "TEXT"
    )
    private String genre;

    @Column (
            name = "first_publish_year"
    )
    private Integer first_publish_year;

    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
    private List<Review> reviews = new ArrayList<>();

    @Column (
            name = "stock",
            updatable = true
    )
    private Integer stock;

    @Column (
            name = "price",
            updatable = true
    )
    private Double price;

    public Book(String title, String author, String cover, String genres, Integer first_publish_year,
                Integer stock, Double price) {
        this.title = title;
        this.author = author;
        this.cover = cover;
        this.genre = genre;
        this.first_publish_year = first_publish_year;
        this.stock = stock;
        this.price = price;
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
                ", genres=" + genre +
                ", first_publish_year=" + first_publish_year +
                '}';
    }
}
