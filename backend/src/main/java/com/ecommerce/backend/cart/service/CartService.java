package com.ecommerce.backend.cart.service;

import org.springframework.stereotype.Service;
import com.ecommerce.backend.cart.repository.CartItemRepository;
import com.ecommerce.backend.cart.entity.CartItem;
import com.ecommerce.backend.auth.entity.User;
import com.ecommerce.backend.product.repository.ProductRepository;
import com.ecommerce.backend.product.entity.Product;
import com.ecommerce.backend.auth.repository.UserRepository;

import java.util.List;
import java.util.Optional;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartService(CartItemRepository cartItemRepository, ProductRepository productRepository, UserRepository userRepository) {
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    public List<CartItem> getForUser(User user) {
        return cartItemRepository.findByUser(user);
    }

    public List<CartItem> getForUsername(String username) {
        return userRepository.findByUsername(username)
                .map(cartItemRepository::findByUser)
                .orElse(List.of());
    }

    public CartItem addToCart(String username, Long productId, int qty) {
        var userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) throw new IllegalArgumentException("User not found");
        Optional<Product> p = productRepository.findById(productId);
        if (p.isEmpty()) throw new IllegalArgumentException("Product not found");
        Product product = p.get();
        CartItem item = new CartItem();
        item.setUser(userOpt.get());
        item.setProduct(product);
        item.setQuantity(qty);
        return cartItemRepository.save(item);
    }
}
