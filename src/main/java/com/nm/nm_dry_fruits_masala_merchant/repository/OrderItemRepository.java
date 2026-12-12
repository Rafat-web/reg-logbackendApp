package com.nm.nm_dry_fruits_masala_merchant.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nm.nm_dry_fruits_masala_merchant.entity.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}