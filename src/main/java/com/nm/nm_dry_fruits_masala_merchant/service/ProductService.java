
package com.nm.nm_dry_fruits_masala_merchant.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.nm.nm_dry_fruits_masala_merchant.entity.Product;
import com.nm.nm_dry_fruits_masala_merchant.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product addProduct(Product product) {
        product.setId(null);
        return productRepository.save(product);
    }

    public Product updateProduct(Long id, Product updatedProduct) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found"));

        existingProduct.setName(updatedProduct.getName());
        existingProduct.setWeight(updatedProduct.getWeight());
        existingProduct.setPrice(updatedProduct.getPrice());
        existingProduct.setCategory(updatedProduct.getCategory());
        existingProduct.setImageUrl(updatedProduct.getImageUrl());

        return productRepository.save(existingProduct);
    }

    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found"));

        productRepository.delete(product);
    }

    // Get all unique categories
    public List<String> getAllCategories() {
        return productRepository.findAll()
                .stream()
                .map(Product::getCategory)
                .filter(category -> category != null && !category.isBlank())
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .collect(Collectors.toList());
    }

    // Add a category
    public String addCategory(String category) {
        String cleanedCategory = category == null ? "" : category.trim();

        if (cleanedCategory.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Category name cannot be empty");
        }

        if (getAllCategories().stream()
                .anyMatch(existing -> existing.equalsIgnoreCase(cleanedCategory))) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Category already exists");
        }

        return cleanedCategory;
    }

    // Rename a category for all its products
    @Transactional
    public void renameCategory(String oldName, String newName) {
        String cleanedName = newName == null ? "" : newName.trim();

        if (cleanedName.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "New category name cannot be empty");
        }

        if (!productRepository.existsByCategoryIgnoreCase(oldName)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Category not found");
        }

        if (oldName.equalsIgnoreCase(cleanedName)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "New category name must be different");
        }

        if (productRepository.existsByCategoryIgnoreCase(cleanedName)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Category name already exists");
        }

        List<Product> products =
                productRepository.findByCategoryIgnoreCase(oldName);

        products.forEach(product -> product.setCategory(cleanedName));

        productRepository.saveAll(products);
    }

    // Delete a category only when no products use it
    public void deleteCategory(String category) {
        if (!productRepository.existsByCategoryIgnoreCase(category)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Category not found");
        }

        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Cannot delete this category because products are assigned to it. Move or delete those products first."
        );
    }
}
