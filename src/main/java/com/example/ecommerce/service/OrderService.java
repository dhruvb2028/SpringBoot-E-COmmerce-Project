package com.example.ecommerce.service;

import com.example.ecommerce.model.*;
import com.example.ecommerce.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Transactional
    public Order createOrder(String userId) {
        List<CartItem> cartItems = cartRepository.findByUserId(userId);
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        double totalAmount = 0.0;
        List<OrderItem> orderItems = new ArrayList<>();

        // Create Order first to get ID (or generate ID manually if needed, but Mongo generates on save)
        Order order = new Order(userId, 0.0, "CREATED", Instant.now());
        order = orderRepository.save(order);

        for (CartItem cartItem : cartItems) {
            Product product = productRepository.findById(cartItem.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));
            
            double price = product.getPrice();
            totalAmount += price * cartItem.getQuantity();

            OrderItem orderItem = new OrderItem(order.getId(), product.getId(), cartItem.getQuantity(), price);
            orderItems.add(orderItem);
        }

        orderItemRepository.saveAll(orderItems);
        order.setTotalAmount(totalAmount);
        order = orderRepository.save(order);

        // Clear cart
        cartRepository.deleteByUserId(userId);

        order.setItems(orderItems);
        return order;
    }

    public Order getOrder(String orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        
        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);
        order.setItems(items);

        Payment payment = paymentRepository.findByOrderId(orderId).orElse(null);
        order.setPayment(payment);

        return order;
    }
}
