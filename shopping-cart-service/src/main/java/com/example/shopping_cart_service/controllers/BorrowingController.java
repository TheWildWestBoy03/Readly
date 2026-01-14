package com.example.shopping_cart_service.controllers;

import com.example.shopping_cart_service.dao.Book;
import com.example.shopping_cart_service.dto.BookDto;
import com.example.shopping_cart_service.services.BorrowingCartService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/borrow")
public class BorrowingController {
    private final BorrowingCartService borrowingCartService;

    @PostMapping("/save-book")
    public ResponseEntity<String> saveBook(@RequestBody BookDto book) {
        return new ResponseEntity<>(this.borrowingCartService.saveBook(book), HttpStatus.OK);
    }

    @DeleteMapping("/delete-book")
    public ResponseEntity<String> deleteBook(@RequestParam Long userId, @RequestParam Long bookId) {
        return new ResponseEntity<>(this.borrowingCartService.deleteBook(userId, bookId), HttpStatus.OK);
    }

    @GetMapping("/get-borrowings")
    public ResponseEntity<List<Book>> getBorrowings(@RequestParam Long userId) {
        return new ResponseEntity<>(this.borrowingCartService.getBooks(userId), HttpStatus.OK);
    }

    @PostMapping("/borrow")
    public ResponseEntity<String> doBorrowing(@RequestBody BookDto bookDto, JwtAuthenticationToken jwtAuthenticationToken) {
        return new ResponseEntity<>(this.borrowingCartService.borrowCart(bookDto, jwtAuthenticationToken), HttpStatus.OK);
    }
}
