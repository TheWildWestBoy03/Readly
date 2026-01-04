package com.example.shopping_cart_service.repositories;

import com.example.shopping_cart_service.dao.ShoppingCart;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ShoppingCartRepository extends CrudRepository<ShoppingCart, Long> {

}
