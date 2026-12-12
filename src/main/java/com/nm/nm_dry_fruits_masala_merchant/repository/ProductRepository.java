
package com.nm.nm_dry_fruits_masala_merchant.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nm.nm_dry_fruits_masala_merchant.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByName(String name);

    List<Product> findByCategoryIgnoreCase(String category);

    boolean existsByCategoryIgnoreCase(String category);

    long countByCategoryIgnoreCase(String category);
}
