package com.ecommerce.backend.cart.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.ecommerce.backend.cart.entity.CartItem;
import com.ecommerce.backend.auth.entity.User;

import java.util.List;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUser(User user);
    void deleteByProduct_Id(Long productId);
}
