package com.ecommerce.backend.category.service;

import com.ecommerce.backend.category.entity.Category;
import com.ecommerce.backend.category.repository.CategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public Page<Category> getCategories(Pageable pageable) {
        return categoryRepository.findAll(pageable);
    }

    public Page<Category> getDefaultCategoryPage() {
        Pageable pageable = PageRequest.of(0, 50, Sort.by(Sort.Direction.ASC, "categoryId"));
        return getCategories(pageable);
    }

    public Category findById(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("category_not_found"));
    }
}
