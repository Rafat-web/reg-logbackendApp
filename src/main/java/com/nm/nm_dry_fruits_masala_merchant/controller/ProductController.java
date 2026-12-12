
package com.nm.nm_dry_fruits_masala_merchant.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nm.nm_dry_fruits_masala_merchant.entity.Product;
import com.nm.nm_dry_fruits_masala_merchant.service.ProductService;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "http://localhost:5173")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> getAllCategories() {
        return ResponseEntity.ok(productService.getAllCategories());
    }

    @PostMapping("/categories")
    public ResponseEntity<String> addCategory(
            @RequestBody Map<String, String> body) {
        String category = body.getOrDefault("category", body.getOrDefault("name", ""));
        return ResponseEntity.ok(productService.addCategory(category));
    }

    @PutMapping("/categories/{oldName}")
    public ResponseEntity<Void> renameCategory(
            @PathVariable String oldName,
            @RequestBody Map<String, String> body) {
        String newName = body.getOrDefault("newName", body.getOrDefault("name", ""));
        productService.renameCategory(oldName, newName);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/categories/{category}")
    public ResponseEntity<Void> deleteCategory(@PathVariable String category) {
        productService.deleteCategory(category);
        return ResponseEntity.noContent().build();
    }

    @PostMapping
    public ResponseEntity<Product> addProduct(@RequestBody Product product) {
        return ResponseEntity.ok(productService.addProduct(product));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable Long id,
            @RequestBody Product product) {
        return ResponseEntity.ok(productService.updateProduct(id, product));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}
