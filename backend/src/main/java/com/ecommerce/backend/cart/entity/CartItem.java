package com.ecommerce.backend.cart.entity;

import jakarta.persistence.*;
import com.ecommerce.backend.product.entity.Product;
import com.ecommerce.backend.auth.entity.User;

@Entity
@Table(name = "cart_items")
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    private Product product;

    private Integer quantity = 1;

    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    public CartItem() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}
