package com.example.shopping_cart_service.services;

import com.example.shopping_cart_service.config.RedissonConfig;
import com.example.shopping_cart_service.dao.*;
import com.example.shopping_cart_service.dto.BookDto;
import com.example.shopping_cart_service.repositories.BorrowedBooksSetRepository;
import com.example.shopping_cart_service.repositories.BorrowingCartRepository;
import com.example.shopping_cart_service.repositories.StockRepository;
import lombok.AllArgsConstructor;
import org.redisson.api.RLock;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
public class BorrowingCartService {
    private static final Integer MAXIMUM_BORROWING_BOOKS = 3;
    private final RedissonConfig redissonConfig;
    private final BorrowingCartRepository borrowingCartRepository;
    private final BorrowedBooksSetRepository borrowedBooksSetRepository;
    private final NotificationHandlingService notificationHandlingService;
    private final StockRepository stockRepository;
    private final RestClient restClient;

    public String updateBookStocks(BookDto book, JwtAuthenticationToken jwt) {
        final String updateBooksUri = "http://books-service:8082/api/v1/books/update";

        final String LOCK_KEY = "SAVE_LOCK_KEY" + book.getUserId();
        RLock lock = redissonConfig.redissonClient().getLock(LOCK_KEY);

        try {
            boolean acquired = lock.tryLock(100, 100, TimeUnit.MILLISECONDS);
            if (acquired) {
                try {
                    BorrowingCart borrowingCart = borrowingCartRepository.findById(book.getUserId()).orElse(null);
                    if (borrowingCart != null) {
                        List<Book> books = borrowingCart.getBooks();
                        for (Book book1 : books) {
                            String response = restClient.put()
                                    .uri(updateBooksUri)
                                    .body(book1)
                                    .httpRequest(request -> {
                                        String token = jwt.getToken().getTokenValue();
                                        request.getHeaders().add(HttpHeaders.AUTHORIZATION, "Bearer " + token);
                                    })
                                    .retrieve().body(String.class);
                        }
                    }
                    return "Ok";
                } catch (Exception e) {
                    return e.getMessage();
                } finally {
                    if (lock.isLocked() && lock.isHeldByCurrentThread()) {
                        lock.unlock();
                    }
                }
            }
        } catch (InterruptedException ex) {
            throw new RuntimeException("Failed to acquire lock", ex);
        }

        return "not ok";
    }

    public String borrowCart(BookDto bookDto, JwtAuthenticationToken authentication) {
        String confirmMessage = updateBookStocks(bookDto, authentication);

        BorrowingCart deletableBorrowingCart = borrowingCartRepository.findById(bookDto.getUserId()).orElse(null);
        String paymentConfirmationMessage = "No Payment Confirmation";
        if (deletableBorrowingCart != null) {
            paymentConfirmationMessage = this.notificationHandlingService.sendNotification(deletableBorrowingCart, authentication);
            BorrowedBooksSet newBorrowedBooks = new BorrowedBooksSet(bookDto.getUserId(),
                    deletableBorrowingCart.getBooks(),
                    authentication.getToken().getClaimAsString("email"),
                    authentication.getToken().getClaimAsString("name"));
            borrowingCartRepository.delete(deletableBorrowingCart);
            borrowedBooksSetRepository.save(newBorrowedBooks);
        }

        return paymentConfirmationMessage + " " + confirmMessage;
    }

    public String saveBook(BookDto bookDto) {
        final String LOCK_KEY = "SAVE_LOCK_KEY" + bookDto.getId();
        RLock lock = redissonConfig.redissonClient().getLock(LOCK_KEY);

        try {
            boolean acquired = lock.tryLock(100, 100, TimeUnit.MILLISECONDS);

            if (acquired) {
                BorrowingCart borrowingCart = this.borrowingCartRepository.findById(bookDto.getUserId()).orElse(null);

                if (borrowingCart == null) {
                    borrowingCart = new BorrowingCart(bookDto.getUserId());
                }

                List<Book> bookList = borrowingCart.getBooks();
                if (bookList.size() >= MAXIMUM_BORROWING_BOOKS) {
                    if (lock.isLocked() && lock.isHeldByCurrentThread()) {
                        lock.unlock();
                    }
                    return "Borrowing cart is full";
                } else {
                    Book newBook = new Book(
                            bookDto.getId(),
                            bookDto.getTitle(),
                            bookDto.getPrice(),
                            1,
                            bookDto.getAuthor(),
                            bookDto.getCover()
                    );

                    Stock currentStock = stockRepository.findById(newBook.getId()).orElse(null);
                    assert currentStock != null;
                    if (currentStock.getStock() < newBook.getStock()) {
                        return "No more items on stock";
                    }

                    currentStock.setStock(currentStock.getStock() - newBook.getStock());
                    stockRepository.save(currentStock);

                    bookList.add(newBook);
                    borrowingCart.setBooks(bookList);
                    this.borrowingCartRepository.save(borrowingCart);

                    if (lock.isLocked() && lock.isHeldByCurrentThread()) {
                        lock.unlock();
                    }
                    return "Book saved";
                }
            }
        } catch (InterruptedException ex) {
            throw new RuntimeException("Failed to acquire lock", ex);
        }

        return null;
    }

    public String deleteBook(final Long userId, final Long bookId) {
        final String LOCK_KEY = "SAVE_LOCK_KEY" + bookId;
        RLock lock = redissonConfig.redissonClient().getLock(LOCK_KEY);

        try {
            boolean acquired = lock.tryLock(100, 100, TimeUnit.MILLISECONDS);

            if (acquired) {
                BorrowingCart borrowingCart = this.borrowingCartRepository.findById(userId).orElse(null);

                if (borrowingCart != null) {
                    List<Book> bookList = borrowingCart.getBooks();

                    if (bookList.isEmpty()) {
                        if (lock.isLocked() && lock.isHeldByCurrentThread()) {
                            lock.unlock();
                        }

                        return "No book for borrowing";
                    }

                    borrowingCart.setBooks(borrowingCart.getBooks().stream().filter((book) -> !book.getId().equals(bookId)).collect(Collectors.toList()));
                    this.borrowingCartRepository.save(borrowingCart);

                    Stock currentStock = stockRepository.findById(bookId).orElse(null);
                    assert currentStock != null;
                    if (currentStock.getStock() < 1) {
                        return "No more items on stock";
                    }

                    currentStock.setStock(currentStock.getStock() - 1);
                    stockRepository.save(currentStock);
                    if (lock.isLocked() && lock.isHeldByCurrentThread()) {
                        lock.unlock();
                    }
                    return "Deleted borrowed book";
                }

                if (lock.isLocked() && lock.isHeldByCurrentThread()) {
                    lock.unlock();
                }

                return "No user found";
            }
        } catch (InterruptedException e) {
            throw new RuntimeException("Failed to acquire lock", e);
        }

        return null;
    }

    public List<Book> getBooks(final long userId) {
        BorrowingCart borrowingCart = this.borrowingCartRepository.findById(userId).orElse(null);

        if (borrowingCart == null) {
            return new ArrayList<>();
        }

        return borrowingCart.getBooks();
    }
}
