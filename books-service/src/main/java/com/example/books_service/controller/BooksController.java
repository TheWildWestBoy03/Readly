package com.example.books_service.controller;

import com.example.books_service.dao.Book;
import com.example.books_service.service.ExternalBooksCallService;
import lombok.Lombok;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.books_service.repositories.BookRepository;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyEmitter;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/books")
public class BooksController {
    public BookRepository bookRepository;
    public ExternalBooksCallService externalBooksCallService;

    public BooksController(BookRepository bookRepository, ExternalBooksCallService externalBooksCallService) {
        this.bookRepository = bookRepository;
        this.externalBooksCallService = externalBooksCallService;
    }

    @GetMapping("/get-best-books")
    public ResponseEntity<List<Book>> getBestBooks() {
        List<Book> bestBooks = bookRepository.findAll().stream().limit(12).toList();
        return new ResponseEntity<>(bestBooks, HttpStatus.OK);
    }

    @GetMapping("/get-books")
    public ResponseEntity<List<Book>> getBooks() {
        List<Book> bookList = bookRepository.findAll().stream().limit(50).toList();
        System.out.println(bookList);
        return new ResponseEntity<>(bookList, HttpStatus.OK);
    }

    @PostMapping("/add-books")
    @PreAuthorize("hasRole('client-admin')")
    public ResponseEntity<String> addBooks() {
        try {
            this.externalBooksCallService.handleAddingExternalBooks();
            return new ResponseEntity<>("Books added ok", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/get-not-secured")
    public String getRawToken(JwtAuthenticationToken auth) {
        return (auth != null) ? auth.getToken().getTokenValue() : "No token provided";
    }
}
