package com.example.shopping_cart_service.services;

import com.example.shopping_cart_service.dao.Book;
import com.example.shopping_cart_service.dao.ShoppingCart;
import com.example.shopping_cart_service.dto.BookDto;
import com.example.shopping_cart_service.repositories.ShoppingCartRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ShoppingCartService {
    private final ShoppingCartRepository shoppingCartRepository;

    public ShoppingCartService(final ShoppingCartRepository shoppingCartRepository) {
        this.shoppingCartRepository = shoppingCartRepository;
    }

    public ShoppingCart getShoppingCart(long id) {
        return shoppingCartRepository.findById(id).orElse(null);
    }

    public ShoppingCart deleteBook(long userId, long id) {
        ShoppingCart shoppingCart = shoppingCartRepository.findById(userId).orElse(null);
        if (shoppingCart != null) {
            shoppingCartRepository.delete(shoppingCart);
            shoppingCart.setBooks(shoppingCart.getBooks().stream().filter((book) -> !book.getId().equals(id)).collect(Collectors.toList()));
            shoppingCartRepository.save(shoppingCart);
        }

        return shoppingCart;
    }

    public Book saveBook(BookDto book) {
        ShoppingCart userShoppingCart = shoppingCartRepository.findById(book.getUserId()).orElse(null);
        if (userShoppingCart == null) {
            userShoppingCart = shoppingCartRepository.save(new ShoppingCart(book.getUserId()));
        }

        shoppingCartRepository.delete(userShoppingCart);
        Book newBook = new Book(
                book.getId(),
                book.getTitle(),
                book.getPrice(),
                book.getStock(),
                book.getAuthor(),
                book.getCover()
        );

        userShoppingCart.getBooks().add(newBook);
        shoppingCartRepository.save(userShoppingCart);

        return newBook;
    }

    public ShoppingCart updateBook(BookDto book) {
        ShoppingCart shoppingCart = shoppingCartRepository.findById(book.getUserId()).orElse(null);
        if (shoppingCart != null) {
            Book newBook = new Book(
                    book.getId(),
                    book.getTitle(),
                    book.getPrice(),
                    book.getStock(),
                    book.getAuthor(),
                    book.getCover()
            );

            List<Book> books = shoppingCart.getBooks();
            books = books.stream()
                    .filter(streamBook -> !streamBook.getId().equals(book.getId()))
                    .collect(Collectors.toList());

            shoppingCart.setBooks(books);
            shoppingCart.getBooks().add(newBook);

            shoppingCartRepository.save(shoppingCart);
        }

        return shoppingCart;
    }
}
