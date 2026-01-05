package com.example.shopping_cart_service.repositories;

import com.example.shopping_cart_service.dao.Stock;
import com.example.shopping_cart_service.dao.Stock;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StockRepository extends CrudRepository<Stock, Long> {

}
