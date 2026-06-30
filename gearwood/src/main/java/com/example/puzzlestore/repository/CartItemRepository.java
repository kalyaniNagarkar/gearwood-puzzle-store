package com.example.puzzlestore.repository;

import com.example.puzzlestore.entity.CartItem;
import com.example.puzzlestore.entity.Product;
import com.example.puzzlestore.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUser(User user);
    Optional<CartItem> findByUserAndProduct(User user, Product product);
    void deleteByUser(User user);
    boolean existsByProduct(Product product);
}
