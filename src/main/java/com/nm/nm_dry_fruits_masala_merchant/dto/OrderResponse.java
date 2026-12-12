
package com.nm.nm_dry_fruits_masala_merchant.dto;

import java.math.BigDecimal;

public class OrderResponse {

    private Long orderId;
    private String message;
    private BigDecimal totalAmount;
    private String orderStatus;

    public OrderResponse(Long orderId, String message,
                         BigDecimal totalAmount, String orderStatus) {
        this.orderId = orderId;
        this.message = message;
        this.totalAmount = totalAmount;
        this.orderStatus = orderStatus;
    }

    public Long getOrderId() {
        return orderId;
    }

    public String getMessage() {
        return message;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getOrderStatus() {
        return orderStatus;
    }
}
