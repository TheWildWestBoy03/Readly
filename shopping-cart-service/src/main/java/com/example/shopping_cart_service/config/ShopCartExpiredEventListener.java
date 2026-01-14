package com.example.shopping_cart_service.config;

import com.example.shopping_cart_service.dao.*;
import com.example.shopping_cart_service.repositories.StockRepository;
import com.example.shopping_cart_service.services.NotificationHandlingService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.core.RedisKeyExpiredEvent;
import org.springframework.data.redis.core.RedisKeyValueAdapter;
import org.springframework.data.redis.repository.configuration.EnableRedisRepositories;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.TimeUnit;

@AllArgsConstructor
@Component
@Slf4j
@EnableRedisRepositories(enableKeyspaceEvents = RedisKeyValueAdapter.EnableKeyspaceEvents.ON_STARTUP)
public class ShopCartExpiredEventListener {
    private final StockRepository stockRepository;
    private final RedissonClient redissonClient;
    private final NotificationHandlingService notificationHandlingService;

    @EventListener
    public void handleRedisKeyExpiredEvent(RedisKeyExpiredEvent<?> event) {
        log.info("ASCULTAT PE SHOPPING CART STERS BRO -------------------------------- ");

        Object object =  event.getValue();
        if (object == null) {
            return;
        }

        log.info(object.toString());

        if (object instanceof ShoppingCart expiredShoppingCart) {
            List<Book> books = expiredShoppingCart.getBooks();

            String lockKey = "lock:expiry:recovery:" + expiredShoppingCart.getId();
            RLock lock = redissonClient.getLock(lockKey);

            try {
                if (lock.tryLock(0, 30, TimeUnit.SECONDS)) {
                    for (Book book : books) {
                        stockRepository.findById(book.getId()).ifPresent(stock -> {
                            stock.setStock(stock.getStock() + book.getStock());
                            stockRepository.save(stock);
                        });
                    }
                }
            } catch (InterruptedException ex) {
                throw new RuntimeException(ex);
            }
        } else if (object instanceof BorrowingCart expiredBorrowingCart) {
            List<Book> books = expiredBorrowingCart.getBooks();

            String lockKey = "lock:expiry:recovery:" + expiredBorrowingCart.getId();
            RLock lock = redissonClient.getLock(lockKey);

            try {
                if (lock.tryLock(0, 30, TimeUnit.SECONDS)) {
                    for (Book book : books) {
                        stockRepository.findById(book.getId()).ifPresent(stock -> {
                            stock.setStock(stock.getStock() + book.getStock());
                            stockRepository.save(stock);
                        });
                    }
                }
            } catch (InterruptedException ex) {
                throw new RuntimeException(ex);
            }
        } else if (object instanceof BorrowedBooksSet expiredBorrowingBookset) {
            List<Book> books = expiredBorrowingBookset.getBorrowedBooks();

            String lockKey = "lock:expiry:recovery:" + expiredBorrowingBookset.getId();
            RLock lock = redissonClient.getLock(lockKey);

            try {
                if (lock.tryLock(0, 30, TimeUnit.SECONDS)) {
                    for (Book book : books) {
                        stockRepository.findById(book.getId()).ifPresent(stock -> {
                            stock.setStock(stock.getStock() + book.getStock());
                            stockRepository.save(stock);
                        });
                    }

                    String paymentConfirmationMessage = this.notificationHandlingService
                            .sendNotification(expiredBorrowingBookset);
                }
            } catch (InterruptedException ex) {
                throw new RuntimeException(ex);
            }
        }
    }
}