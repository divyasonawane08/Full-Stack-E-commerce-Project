package com.ecommerce.backend.product.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ecommerce.backend.cart.repository.CartItemRepository;
import com.ecommerce.backend.product.repository.ProductRepository;
import com.ecommerce.backend.product.entity.Product;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CartItemRepository cartItemRepository;

    public ProductService(ProductRepository productRepository, CartItemRepository cartItemRepository) {
        this.productRepository = productRepository;
        this.cartItemRepository = cartItemRepository;
    }

    public Product save(Product p) { return productRepository.save(p); }
    public List<Product> listAll() { return productRepository.findAll(); }
    public Optional<Product> findById(Long id) { return productRepository.findById(id); }
    @Transactional
    public void delete(Long id) {
        cartItemRepository.deleteByProduct_Id(id);
        productRepository.deleteById(id);
    }
    public List<Product> findByCategory(String category) { return productRepository.findByCategory(category); }
}
