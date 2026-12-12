
package com.nm.nm_dry_fruits_masala_merchant.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nm.nm_dry_fruits_masala_merchant.dto.OrderRequest;
import com.nm.nm_dry_fruits_masala_merchant.entity.Order;
import com.nm.nm_dry_fruits_masala_merchant.entity.OrderItem;
import com.nm.nm_dry_fruits_masala_merchant.entity.Product;
import com.nm.nm_dry_fruits_masala_merchant.repository.OrderItemRepository;
import com.nm.nm_dry_fruits_masala_merchant.repository.OrderRepository;
import com.nm.nm_dry_fruits_masala_merchant.repository.ProductRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;

    public OrderService(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            ProductRepository productRepository) {

        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Order> getOrdersByEmail(String email) {
        if (email == null || email.isBlank()) {
            return List.of();
        }
        return orderRepository.findByEmailIgnoreCaseOrderByCreatedAtDesc(email.trim());
    }

    @Transactional
    public Order createPendingOrder(OrderRequest request) {

        if (request == null || request.getItems() == null
                || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("Your cart is empty.");
        }

        Order order = new Order();

        order.setCustomerName(request.getCustomerName());
        order.setMobileNumber(request.getMobileNumber());
        order.setEmail(request.getEmail());
        order.setDeliveryAddress(request.getDeliveryAddress());
        order.setPinCode(request.getPinCode());

        order.setOrderStatus("PENDING");
        order.setPaymentStatus("PENDING");

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (var item : request.getItems()) {

            if (item == null
                    || item.getProductName() == null
                    || item.getProductName().isBlank()
                    || item.getQuantity() == null
                    || item.getQuantity() < 1
                    || item.getQuantity() > 100) {

                throw new IllegalArgumentException(
                        "Invalid product details.");
            }

            Product product = productRepository
                    .findByName(item.getProductName().trim())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Product not found: " + item.getProductName()));

            BigDecimal unitPrice = product.getPrice();

            if (unitPrice == null || unitPrice.signum() <= 0) {
                throw new IllegalArgumentException(
                        "Invalid product price.");
            }

            BigDecimal lineTotal = unitPrice.multiply(
                    BigDecimal.valueOf(item.getQuantity()));

            OrderItem orderItem = new OrderItem();

            orderItem.setProductName(product.getName());
            orderItem.setWeight(product.getWeight());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setUnitPrice(unitPrice);
            orderItem.setLineTotal(lineTotal);
            orderItem.setOrder(order);

            orderItems.add(orderItem);
            totalAmount = totalAmount.add(lineTotal);
        }

        order.setTotalAmount(totalAmount);

        Order savedOrder = orderRepository.save(order);

        orderItemRepository.saveAll(orderItems);

        return savedOrder;
    }

    @Transactional
    public void attachRazorpayOrderId(
            Long localOrderId,
            String razorpayOrderId) {

        Order order = orderRepository.findById(localOrderId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Customer order not found."));

        if (razorpayOrderId == null || razorpayOrderId.isBlank()) {
            throw new IllegalArgumentException(
                    "Invalid Razorpay order ID.");
        }

        order.setRazorpayOrderId(razorpayOrderId);
        orderRepository.save(order);
    }

    @Transactional
    public Order markPaymentSuccessful(
            Long localOrderId,
            String razorpayOrderId,
            String paymentId) {

        Order order = orderRepository.findById(localOrderId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Customer order not found."));

        if (order.getRazorpayOrderId() == null
                || !order.getRazorpayOrderId().equals(razorpayOrderId)) {
            throw new IllegalArgumentException(
                    "Payment order does not match.");
        }

        if ("PAID".equalsIgnoreCase(order.getPaymentStatus())) {
            throw new IllegalArgumentException(
                    "This order has already been paid.");
        }

        if (paymentId == null || paymentId.isBlank()) {
            throw new IllegalArgumentException("Invalid payment ID.");
        }

        order.setRazorpayPaymentId(paymentId);
        order.setPaymentStatus("PAID");
        order.setOrderStatus("CONFIRMED");

        return orderRepository.save(order);
    }
}
