
package com.nm.nm_dry_fruits_masala_merchant.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nm.nm_dry_fruits_masala_merchant.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findAllByOrderByCreatedAtDesc();

    List<Order> findByEmailIgnoreCaseOrderByCreatedAtDesc(String email);

    Optional<Order> findByRazorpayOrderId(String razorpayOrderId);

}
