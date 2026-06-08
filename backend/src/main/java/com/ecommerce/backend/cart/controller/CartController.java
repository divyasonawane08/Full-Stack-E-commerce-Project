package com.ecommerce.backend.cart.controller;

import org.springframework.web.bind.annotation.*;
import com.ecommerce.backend.cart.service.CartService;
import com.ecommerce.backend.cart.entity.CartItem;
import com.ecommerce.backend.auth.entity.User;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/user/{username}")
    public List<CartItem> getForUser(@PathVariable String username) {
        return cartService.getForUsername(username);
    }

    @PostMapping("/add")
    public CartItem add(@RequestParam String username, @RequestParam Long productId, @RequestParam int qty) {
        return cartService.addToCart(username, productId, qty);
    }
}
