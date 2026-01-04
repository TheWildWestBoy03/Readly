package com.example.shopping_cart_service.controllers;

import com.example.shopping_cart_service.dao.Book;
import com.example.shopping_cart_service.dao.ShoppingCart;
import com.example.shopping_cart_service.dto.BookDto;
import com.example.shopping_cart_service.services.ShoppingCartService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/shopping-cart")
public class ShoppingCartController {
    private final ShoppingCartService shoppingCartService;

    public ShoppingCartController(ShoppingCartService shoppingCartService) {
        this.shoppingCartService = shoppingCartService;
    }

    @PostMapping("/save-book")
    public ResponseEntity<Book> saveBook(@RequestBody BookDto bookDto) {
        Book book = shoppingCartService.saveBook(bookDto);
        return new ResponseEntity<>(book, HttpStatus.OK);
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<ShoppingCart> getShoppingCart(@PathVariable long id) {
        ShoppingCart shoppingCart = shoppingCartService.getShoppingCart(id);
        return new ResponseEntity<>(shoppingCart, HttpStatus.OK);
    }

    @DeleteMapping("/delete-book")
    public ResponseEntity<ShoppingCart> deleteBook(@RequestParam long userId, @RequestParam long id) {
        ShoppingCart shoppingCart = shoppingCartService.deleteBook(userId, id);
        return new ResponseEntity<>(shoppingCart, HttpStatus.OK);
    }

    @PutMapping("/update/")
    public ResponseEntity<ShoppingCart> putBook(@RequestBody BookDto bookDto) {
        ShoppingCart shoppingCart = shoppingCartService.updateBook(bookDto);
        return new ResponseEntity<>(shoppingCart, HttpStatus.OK);
    }
}
