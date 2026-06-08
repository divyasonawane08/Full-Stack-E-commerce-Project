package com.ecommerce.backend.product.controller;

import com.ecommerce.backend.category.entity.Category;
import com.ecommerce.backend.category.service.CategoryService;
import com.ecommerce.backend.product.dto.ProductCreateRequest;
import org.springframework.web.bind.annotation.*;
import com.ecommerce.backend.product.entity.Product;
import com.ecommerce.backend.product.service.ProductService;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;

    public ProductController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @PostMapping
    public Product create(@RequestBody ProductCreateRequest request) {
        Product product = new Product();
        product.setName(request.getProductName());
        product.setDescription(request.getDescription());
        product.setImage(request.getImage());
        product.setPrice(request.getPrice());
        product.setStock(request.getQuantity());
        return productService.save(product);
    }

    @PutMapping("/{id}")
    public Product update(@PathVariable("id") Long id, @RequestBody ProductCreateRequest request) {
        Product product = productService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("product_not_found"));
        product.setName(request.getProductName());
        product.setDescription(request.getDescription());
        product.setImage(request.getImage());
        product.setPrice(request.getPrice());
        product.setStock(request.getQuantity());
        return productService.save(product);
    }

    @PostMapping({"/admin/categories/{categoryId}/product", "/seller/categories/{categoryId}/product"})
    public Product createInCategory(@PathVariable("categoryId") Long categoryId, @RequestBody ProductCreateRequest request) {
        Category category = categoryService.findById(categoryId);

        Product product = new Product();
        product.setName(request.getProductName());
        product.setDescription(request.getDescription());
        product.setImage(request.getImage());
        product.setPrice(request.getPrice());
        product.setStock(request.getQuantity());
        product.setCategory(category.getCategoryName());

        return productService.save(product);
    }

        @GetMapping
        public List<Product> list(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "sortOrder", required = false, defaultValue = "asc") String sortOrder
        ) {
        List<Product> products = productService.listAll();

        if (keyword != null && !keyword.isBlank()) {
            String loweredKeyword = keyword.toLowerCase(Locale.ROOT);
            products = products.stream()
                .filter(product ->
                    matches(product.getName(), loweredKeyword)
                        || matches(product.getDescription(), loweredKeyword)
                        || matches(product.getCategory(), loweredKeyword))
                .collect(Collectors.toList());
        }

        Comparator<Product> comparator = Comparator.comparing(
            product -> product.getPrice() == null ? 0.0 : product.getPrice()
        );
        if ("desc".equalsIgnoreCase(sortOrder)) {
            comparator = comparator.reversed();
        }

        return products.stream()
            .sorted(comparator)
            .collect(Collectors.toList());
        }

        private boolean matches(String value, String keyword) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(keyword);
        }

    @GetMapping("/{id}")
    public Product get(@PathVariable("id") Long id) { return productService.findById(id).orElse(null); }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable("id") Long id) { productService.delete(id); }
}
