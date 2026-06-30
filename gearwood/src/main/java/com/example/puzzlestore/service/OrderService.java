package com.example.puzzlestore.service;

import com.example.puzzlestore.entity.Order;
import com.example.puzzlestore.entity.User;
import com.example.puzzlestore.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    public List<Order> getOrdersForUser(User user) {
        return orderRepository.findByUserOrderByOrderDateTimeDesc(user);
    }

    public Optional<Order> findByOrderNumberAndUser(String orderNumber, User user) {
        return orderRepository.findByOrderNumberAndUser(orderNumber, user);
    }
}
