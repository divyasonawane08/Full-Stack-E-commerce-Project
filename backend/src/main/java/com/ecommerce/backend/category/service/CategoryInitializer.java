package com.ecommerce.backend.category.service;

import com.ecommerce.backend.category.entity.Category;
import com.ecommerce.backend.category.repository.CategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CategoryInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;

    public CategoryInitializer(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public void run(String... args) {
        if (categoryRepository.count() > 0) {
            return;
        }

        categoryRepository.saveAll(List.of(
                new Category("Electronics"),
                new Category("Fashion"),
                new Category("Home & Kitchen"),
                new Category("Beauty"),
                new Category("Books"),
                new Category("Sports")
        ));
    }
}
