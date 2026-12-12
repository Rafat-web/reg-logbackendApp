
package com.nm.nm_dry_fruits_masala_merchant.service;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.nm.nm_dry_fruits_masala_merchant.entity.Product;
import com.nm.nm_dry_fruits_masala_merchant.repository.ProductRepository;

@Component
public class ProductDataInitializer implements CommandLineRunner {

    private final ProductRepository productRepository;

    public ProductDataInitializer(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {

        addProduct("Kashmiri Red Chilli Powder", "250g", 180, "Authentic Spices");
        addProduct("Premium Turmeric Powder", "250g", 120, "Authentic Spices");
        addProduct("Black Pepper", "200g", 220, "Authentic Spices");
        addProduct("Cumin Seeds", "250g", 140, "Authentic Spices");
        addProduct("Coriander Powder", "250g", 130, "Authentic Spices");
        addProduct("Garam Masala", "100g", 95, "Authentic Spices");

        addProduct("Premium California Almonds", "500g", 850, "Dry Fruits");
        addProduct("Premium Cashew Nuts", "500g", 950, "Dry Fruits");
        addProduct("Afghani Green Pistachios", "250g", 550, "Dry Fruits");
        addProduct("Premium Arabian Dates", "500g", 450, "Dry Fruits");
        addProduct("Golden Raisins", "250g", 220, "Dry Fruits");
        addProduct("Premium Dried Figs", "250g", 380, "Dry Fruits");

        addProduct("Premium Kashmiri Walnuts", "500g", 650, "Premium Nuts");
        addProduct("Australian Macadamia Nuts", "250g", 750, "Premium Nuts");
        addProduct("Premium Turkish Hazelnuts", "250g", 420, "Premium Nuts");
        addProduct("American Pecan Nuts", "250g", 580, "Premium Nuts");
        addProduct("Premium Brazil Nuts", "250g", 600, "Premium Nuts");
        addProduct("Premium Pine Nuts", "100g", 450, "Premium Nuts");

        addProduct("Premium Pumpkin Seeds", "250g", 280, "Seeds");
        addProduct("Premium Sunflower Seeds", "250g", 180, "Seeds");
        addProduct("Natural Chia Seeds", "250g", 220, "Seeds");
        addProduct("Organic Flax Seeds", "250g", 150, "Seeds");
        addProduct("Watermelon Seeds", "250g", 200, "Seeds");
        addProduct("Premium Basil Seeds (Sabja)", "100g", 120, "Seeds");
    }

    private void addProduct(
            String name,
            String weight,
            double price,
            String category) {

        if (productRepository.findByName(name).isPresent()) {
            return;
        }

        Product product = new Product();

        product.setName(name);
        product.setWeight(weight);
        product.setPrice(BigDecimal.valueOf(price));
        product.setCategory(category);

        productRepository.save(product);
    }
}
