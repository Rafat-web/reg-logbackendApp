
package com.nm.nm_dry_fruits_masala_merchant.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nm.nm_dry_fruits_masala_merchant.entity.Category;
import com.nm.nm_dry_fruits_masala_merchant.entity.Product;
import com.nm.nm_dry_fruits_masala_merchant.repository.CategoryRepository;
import com.nm.nm_dry_fruits_masala_merchant.repository.ProductRepository;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(
            CategoryRepository categoryRepository,
            ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    // Import existing product categories into the categories table
    @Transactional
    public List<Category> getAllCategories() {

        List<String> existingCategories = productRepository.findAll()
                .stream()
                .map(Product::getCategory)
                .filter(name -> name != null && !name.isBlank())
                .distinct()
                .toList();

        for (String name : existingCategories) {
            if (!categoryRepository.existsByNameIgnoreCase(name)) {
                Category category = new Category();
                category.setName(name.trim());
                categoryRepository.save(category);
            }
        }

        return categoryRepository.findAll()
                .stream()
                .sorted((a, b) ->
                    a.getName().compareToIgnoreCase(b.getName()))
                .toList();
    }

    // Add category
    public Category addCategory(String name) {

        String cleanedName = name == null ? "" : name.trim();

        if (cleanedName.isEmpty()) {
            throw new RuntimeException("Category name is required");
        }

        if (categoryRepository.existsByNameIgnoreCase(cleanedName)) {
            throw new RuntimeException("Category already exists");
        }

        Category category = new Category();
        category.setName(cleanedName);

        return categoryRepository.save(category);
    }

    // Rename category and update associated products
    @Transactional
    public Category renameCategory(Long id, String newName) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Category not found"));

        String cleanedName = newName == null ? "" : newName.trim();

        if (cleanedName.isEmpty()) {
            throw new RuntimeException("Category name is required");
        }

        if (categoryRepository.existsByNameIgnoreCase(cleanedName)) {
            throw new RuntimeException("Category name already exists");
        }

        String oldName = category.getName();

        List<Product> products =
                productRepository.findByCategoryIgnoreCase(oldName);

        products.forEach(product ->
                product.setCategory(cleanedName));

        productRepository.saveAll(products);

        category.setName(cleanedName);

        return categoryRepository.save(category);
    }

    // Delete category only when no products use it
    public void deleteCategory(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Category not found"));

        if (productRepository.existsByCategoryIgnoreCase(category.getName())) {
            throw new RuntimeException(
                "Move or delete the products in this category before deleting it."
            );
        }

        categoryRepository.delete(category);
    }
}
