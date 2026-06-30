package com.example.puzzlestore.repository;

import com.example.puzzlestore.entity.Order;
import com.example.puzzlestore.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserOrderByOrderDateTimeDesc(User user);
    Optional<Order> findByOrderNumber(String orderNumber);
    Optional<Order> findByOrderNumberAndUser(String orderNumber, User user);
}
