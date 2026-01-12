package com.example.shopping_cart_service.controllers;

import com.example.shopping_cart_service.dao.Book;
import com.example.shopping_cart_service.dao.ShoppingCart;
import com.example.shopping_cart_service.dto.BookDto;
import com.example.shopping_cart_service.repositories.StockRepository;
import com.example.shopping_cart_service.services.ShoppingCartService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/shopping-cart")
public class ShoppingCartController {
    private final ShoppingCartService shoppingCartService;
    private final StockRepository stockRepository;

    public ShoppingCartController(ShoppingCartService shoppingCartService,
                                  StockRepository stockRepository) {
        this.shoppingCartService = shoppingCartService;
        this.stockRepository = stockRepository;
    }

    @PostMapping("/save-book")
    public ResponseEntity<?> saveBook(@RequestBody BookDto bookDto) {
        Book book = shoppingCartService.saveBook(bookDto);
        if (book == null) {
            return new ResponseEntity<>("Insuficiente carti in stoc", HttpStatus.OK);
        }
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
    public ResponseEntity<?> putBook(@RequestBody BookDto bookDto) {
        ShoppingCart shoppingCart = shoppingCartService.updateBook(bookDto);

        if (shoppingCart == null) {
            return new ResponseEntity<>("Insuficiente carti in stoc", HttpStatus.OK);
        }
        return new ResponseEntity<>(shoppingCart, HttpStatus.OK);
    }

    @PostMapping("/pay")
    public ResponseEntity<String> payBooks(
            JwtAuthenticationToken jwtAuthenticationToken,
            @RequestBody BookDto bookDto) {
        return new ResponseEntity<>(shoppingCartService.payService(bookDto,
                jwtAuthenticationToken), HttpStatus.OK);
    }
}
