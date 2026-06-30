package com.example.puzzlestore.service;

import com.example.puzzlestore.dto.CheckoutForm;
import com.example.puzzlestore.entity.*;
import com.example.puzzlestore.payment.gateway.PaymentProcessor;
import com.example.puzzlestore.payment.model.PaymentRequest;
import com.example.puzzlestore.payment.model.PaymentResult;
import com.example.puzzlestore.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CheckoutService {

    private final CartService cartService;
    private final PaymentProcessor paymentProcessor;
    private final OrderRepository orderRepository;

    @Transactional
    public Order checkout(User user, CheckoutForm form) {
        List<CartItem> cartItems = cartService.getCartItems(user);

        if (cartItems.isEmpty()) {
            throw new IllegalStateException("Cart is empty.");
        }

        // Check for inactive products
        for (CartItem item : cartItems) {
            if (!item.getProduct().isActive()) {
                throw new IllegalStateException("Product '" + item.getProduct().getName() + "' is no longer available.");
            }
        }

        BigDecimal subtotal = cartService.calculateSubtotal(cartItems);
        BigDecimal tax = cartService.calculateTax(subtotal);
        BigDecimal shipping = cartService.calculateShipping(subtotal);
        BigDecimal total = cartService.calculateTotal(subtotal, tax, shipping);

        // Process payment
        PaymentRequest paymentRequest = new PaymentRequest(
                form.getCardholderName(),
                form.getCardNumber(),
                form.getExpirationMonth(),
                form.getExpirationYear(),
                form.getCvv(),
                total
        );

        PaymentResult result = paymentProcessor.processPayment(paymentRequest);

        if (!result.isApproved()) {
            throw new IllegalStateException("Payment declined: " + result.getMessage());
        }

        // Create order
        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setUser(user);
        order.setOrderDateTime(LocalDateTime.now());
        order.setStatus(OrderStatus.PAID);
        order.setSubtotal(subtotal);
        order.setTaxAmount(tax);
        order.setShippingAmount(shipping);
        order.setTotalAmount(total);
        order.setTransactionId(result.getTransactionId());

        order.setShippingName(form.getShippingName());
        order.setShippingAddress(form.getShippingAddress());
        order.setShippingAddress2(form.getShippingAddress2());
        order.setShippingCity(form.getShippingCity());
        order.setShippingState(form.getShippingState());
        order.setShippingZip(form.getShippingZip());

        Order savedOrder = orderRepository.save(order);

        // Create order items
        for (CartItem cartItem : cartItems) {
            OrderItem oi = new OrderItem();
            oi.setOrder(savedOrder);
            oi.setProduct(cartItem.getProduct());
            oi.setProductNameAtPurchase(cartItem.getProduct().getName());
            oi.setUnitPriceAtPurchase(cartItem.getProduct().getPrice());
            oi.setQuantity(cartItem.getQuantity());
            oi.setLineTotal(cartItem.getLineTotal());
            savedOrder.getItems().add(oi);
        }

        orderRepository.save(savedOrder);

        // Clear cart
        cartService.clearCart(user);

        return savedOrder;
    }

    private String generateOrderNumber() {
        return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
