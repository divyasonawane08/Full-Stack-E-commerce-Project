package com.ecommerce.backend.order.controller;

import org.springframework.web.bind.annotation.*;
import com.ecommerce.backend.order.entity.OrderEntity;
import com.ecommerce.backend.order.service.OrderService;
import org.springframework.http.ResponseEntity;
import com.ecommerce.backend.auth.entity.User;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import com.ecommerce.backend.order.dto.OrderListResponse;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public OrderEntity placeOrder(@RequestParam String username, @RequestParam Double total, @RequestParam(required = false) String paymentMethod) {
        return orderService.placeOrder(username, total, paymentMethod);
    }

    @GetMapping("/user/{username}")
    public List<OrderListResponse> listForUser(@PathVariable String username) {
        return orderService.findByUsername(username).stream()
                .map(o -> new OrderListResponse(
                        o.getId(),
                        o.getUser() != null ? o.getUser().getEmail() : null,
                        o.getTotal(),
                        o.getStatus(),
                        o.getCreatedAt()))
                .collect(Collectors.toList());
    }

        @GetMapping("/me")
        public List<OrderListResponse> listForCurrentUser(Authentication authentication) {
                Long userId = currentUserId(authentication);
                if (userId == null) {
            return List.of();
        }
            return orderService.findByUserId(userId).stream()
            .map(o -> new OrderListResponse(
                o.getId(),
                o.getUser() != null ? o.getUser().getEmail() : null,
                o.getTotal(),
                o.getStatus(),
                o.getCreatedAt()))
            .collect(Collectors.toList());
        }

            private Long currentUserId(Authentication authentication) {
            if (authentication == null) {
                return null;
            }

            Object principal = authentication.getPrincipal();
            if (principal instanceof User user) {
                    return user.getId();
            }

                return null;
        }

    @GetMapping
    public List<OrderListResponse> listAll() {
        return orderService.listAll().stream()
                .map(o -> new OrderListResponse(
                        o.getId(),
                        o.getUser() != null ? o.getUser().getEmail() : null,
                        o.getTotal(),
                        o.getStatus(),
                        o.getCreatedAt()))
                .collect(Collectors.toList());
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Map<String, Object>> updateStatus(@PathVariable Long id, @RequestParam String status) {
        OrderEntity updatedOrder = orderService.updateStatus(id, status);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("message", "Order status updated successfully");
        body.put("id", updatedOrder.getId());
        body.put("status", updatedOrder.getStatus());

        return ResponseEntity.ok(body);
    }
}