package com.example.shopping_cart_service.repositories;

import com.example.shopping_cart_service.dao.BorrowingCart;
import com.example.shopping_cart_service.dao.ShoppingCart;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BorrowingCartRepository extends CrudRepository<BorrowingCart, Long> {

}
