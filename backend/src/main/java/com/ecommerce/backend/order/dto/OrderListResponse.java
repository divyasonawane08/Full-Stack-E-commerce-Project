package com.ecommerce.backend.order.dto;

import java.time.Instant;

public class OrderListResponse {

    private Long id;
    private String email;
    private Double totalAmount;
    private String orderStatus;
    private Instant orderDate;

    public OrderListResponse(Long id, String email, Double totalAmount, String orderStatus, Instant orderDate) {
        this.id = id;
        this.email = email;
        this.totalAmount = totalAmount;
        this.orderStatus = orderStatus;
        this.orderDate = orderDate;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public Instant getOrderDate() {
        return orderDate;
    }
}