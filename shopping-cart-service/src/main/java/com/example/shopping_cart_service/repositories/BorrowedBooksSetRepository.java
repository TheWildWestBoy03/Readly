package com.example.shopping_cart_service.repositories;

import com.example.shopping_cart_service.dao.BorrowedBooksSet;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BorrowedBooksSetRepository extends CrudRepository<BorrowedBooksSet, Integer> {
}
