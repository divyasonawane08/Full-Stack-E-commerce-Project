package com.ecommerce.backend.admin.controller;

import com.ecommerce.backend.order.repository.OrderRepository;
import com.ecommerce.backend.product.repository.ProductRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/app")
public class AdminAnalyticsController {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public AdminAnalyticsController(ProductRepository productRepository, OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    @GetMapping("/analytics")
    public Map<String, Object> analytics() {
        long totalProducts = productRepository.count();
        long totalOrders = orderRepository.count();
        double totalRevenue = orderRepository.findAll().stream()
                .mapToDouble(order -> order.getTotal() == null ? 0.0 : order.getTotal())
                .sum();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("productCount", totalProducts);
        response.put("totalOrders", totalOrders);
        response.put("totalRevenue", totalRevenue);
        return response;
    }
}
