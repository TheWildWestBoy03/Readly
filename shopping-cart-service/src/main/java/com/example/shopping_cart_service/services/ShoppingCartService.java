package com.example.shopping_cart_service.services;

import com.example.shopping_cart_service.config.RedissonConfig;
import com.example.shopping_cart_service.dao.Book;
import com.example.shopping_cart_service.dao.ShoppingCart;
import com.example.shopping_cart_service.dao.Stock;
import com.example.shopping_cart_service.dto.BookDto;
import com.example.shopping_cart_service.repositories.ShoppingCartRepository;
import com.example.shopping_cart_service.repositories.StockRepository;
import org.redisson.api.RLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class ShoppingCartService {
    private final RedissonConfig redissonConfig;
    private final ShoppingCartRepository shoppingCartRepository;
    private final StockRepository stockRepository;
    private final RestClient restClient;
    private final NotificationHandlingService notificationHandlingService;

    public ShoppingCartService(final ShoppingCartRepository shoppingCartRepository,
                               final StockRepository stockRepository,
                               RestClient restClient,
                               RedissonConfig redissonConfig,
                               NotificationHandlingService notificationHandlingService) {
        this.shoppingCartRepository = shoppingCartRepository;
        this.stockRepository = stockRepository;
        this.restClient = restClient;
        this.redissonConfig = redissonConfig;
        this.notificationHandlingService = notificationHandlingService;
    }

    public ShoppingCart getShoppingCart(long id) {
        return shoppingCartRepository.findById(id).orElse(null);
    }

    public ShoppingCart deleteBook(long userId, long id) {
        final String LOCK_KEY = "SAVE_LOCK_KEY" + id;

        RLock lock = redissonConfig.redissonClient().getLock(LOCK_KEY);

        try {
            boolean acquired = lock.tryLock(100, 100, TimeUnit.MILLISECONDS);

            if (acquired) {
                ShoppingCart shoppingCart = shoppingCartRepository.findById(userId).orElse(null);
                if (shoppingCart != null) {
                    shoppingCartRepository.delete(shoppingCart);

                    Book shoppingCartBook = shoppingCart.getBooks().stream().filter((book) -> book.getId() == id).findFirst().get();
                    shoppingCart.setBooks(shoppingCart.getBooks().stream().filter((book) -> !book.getId().equals(id)).collect(Collectors.toList()));
                    Integer itemStock = shoppingCartBook.getStock();
                    shoppingCartRepository.save(shoppingCart);

                    Stock currentStock = stockRepository.findById(id).orElse(null);
                    assert currentStock != null;
                    currentStock.setStock(currentStock.getStock() + itemStock);
                    stockRepository.save(currentStock);
                }

                if (lock.isLocked() && lock.isHeldByCurrentThread()) {
                    lock.unlock();
                }

                return shoppingCart;
            }
        } catch (InterruptedException ex) {
            throw new RuntimeException("Failed to acquire lock", ex);
        }

        return null;
    }

    public Book saveBook(BookDto book) {
        final String LOCK_KEY = "SAVE_LOCK_KEY" + book.getId();

        RLock lock = redissonConfig.redissonClient().getLock(LOCK_KEY);

        try {
            boolean acquired = lock.tryLock(100, 100, TimeUnit.MILLISECONDS);

            if (acquired) {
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


                Stock currentStock = stockRepository.findById(newBook.getId()).orElse(null);
                assert currentStock != null;
                if (currentStock.getStock() < newBook.getStock()) {
                    return null;
                }

                userShoppingCart.getBooks().add(newBook);
                shoppingCartRepository.save(userShoppingCart);

                currentStock.setStock(currentStock.getStock() - newBook.getStock());
                stockRepository.save(currentStock);

                if (lock.isLocked() && lock.isHeldByCurrentThread()) {
                    lock.unlock();
                }

                return newBook;
            }

        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        return null;
    }

    public ShoppingCart updateBook(BookDto book) {
        final String LOCK_KEY = "SAVE_LOCK_KEY" + book.getId();

        RLock lock = redissonConfig.redissonClient().getLock(LOCK_KEY);

        try {
            boolean acquired = lock.tryLock(100, 100, TimeUnit.MILLISECONDS);

            if (acquired) {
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
                    Book modifiedBookCommand = books.stream()
                            .filter(streamBook -> streamBook.getId().equals(book.getId())).findFirst().get();

                    books = books.stream()
                            .filter(streamBook -> !streamBook.getId().equals(book.getId()))
                            .collect(Collectors.toList());

                    Stock itemStock = stockRepository.findById(book.getId()).orElse(null);
                    assert itemStock != null;

                    if (itemStock.getStock() - book.getStock() + modifiedBookCommand.getStock() < 0) {
                        return null;
                    }

                    itemStock.setStock(itemStock.getStock() - book.getStock() + modifiedBookCommand.getStock());
                    shoppingCart.setBooks(books);
                    shoppingCart.getBooks().add(newBook);

                    shoppingCartRepository.save(shoppingCart);

                    if (lock.isLocked() && lock.isHeldByCurrentThread()) {
                        lock.unlock();
                    }

                    return shoppingCart;
                }
            }
        } catch (InterruptedException exception) {
            throw new RuntimeException(exception);
        }

        return null;
    }

    public String updateBookStocks(BookDto book, JwtAuthenticationToken jwt) {
        final String updateBooksUri = "http://books-service:8082/api/v1/books/update";

        final String LOCK_KEY = "SAVE_LOCK_KEY" + book.getUserId();
        RLock lock = redissonConfig.redissonClient().getLock(LOCK_KEY);

        try {
            boolean acquired = lock.tryLock(100, 100, TimeUnit.MILLISECONDS);
            if (acquired) {
                try {
                    ShoppingCart shoppingCart = shoppingCartRepository.findById(book.getUserId()).orElse(null);
                    if (shoppingCart != null) {
                        List<Book> books = shoppingCart.getBooks();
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

    public String payService(BookDto book, JwtAuthenticationToken jwt) {
        String confirmMessage = updateBookStocks(book, jwt);
        ShoppingCart deletableShoppingCart = shoppingCartRepository.findById(book.getUserId()).orElse(null);
        String paymentConfirmationMessage = "No Payment Confirmation";
        if (deletableShoppingCart != null) {
            paymentConfirmationMessage = this.notificationHandlingService.sendNotification(deletableShoppingCart, jwt);
            shoppingCartRepository.delete(deletableShoppingCart);
        }

        return paymentConfirmationMessage + " " + confirmMessage;
    }
}
