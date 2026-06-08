package com.ecommerce.backend.order.service;

import org.springframework.stereotype.Service;
import com.ecommerce.backend.order.repository.OrderRepository;
import com.ecommerce.backend.order.entity.OrderEntity;
import com.ecommerce.backend.auth.entity.User;
import com.ecommerce.backend.auth.repository.UserRepository;

import java.util.List;
import java.util.Optional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public OrderService(OrderRepository orderRepository, UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    public OrderEntity create(OrderEntity order) { return orderRepository.save(order); }
    public List<OrderEntity> listAll() { return orderRepository.findAll(); }

    public OrderEntity placeOrder(String username, Double total, String paymentMethod) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));

        OrderEntity order = new OrderEntity();
        order.setUser(user);
        order.setTotal(total);
        order.setStatus("PLACED");
        order.setPaymentMethod(paymentMethod == null || paymentMethod.isBlank() ? "CARD" : paymentMethod);
        order.setPaymentStatus("PAID");
        return orderRepository.save(order);
    }

    public List<OrderEntity> findByUsername(String username) {
        Optional<User> user = userRepository.findByUsername(username);
        if (user.isEmpty()) {
            throw new IllegalArgumentException("User not found");
        }

        return orderRepository.findAll().stream()
            .filter(order -> order.getUser() != null && username.equals(order.getUser().getUsername()))
            .toList();
    }

    public List<OrderEntity> findByUserId(Long userId) {
        if (userId == null) {
            return List.of();
        }

        return orderRepository.findAll().stream()
            .filter(order -> order.getUser() != null && userId.equals(order.getUser().getId()))
            .toList();
    }

    public OrderEntity updateStatus(Long id, String status) {
        OrderEntity order = orderRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        order.setStatus(status);
        return orderRepository.save(order);
    }
}
