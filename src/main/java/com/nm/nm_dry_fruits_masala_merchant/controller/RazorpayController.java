
package com.nm.nm_dry_fruits_masala_merchant.controller;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

import org.json.JSONObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.razorpay.RazorpayException;
import com.nm.nm_dry_fruits_masala_merchant.dto.OrderRequest;
import com.nm.nm_dry_fruits_masala_merchant.entity.Order;
import com.nm.nm_dry_fruits_masala_merchant.service.OrderService;
import com.nm.nm_dry_fruits_masala_merchant.service.RazorpayService;

@RestController
@RequestMapping("/api/payment")
@CrossOrigin(origins = "http://localhost:5173")
public class RazorpayController {

    private final RazorpayService razorpayService;
    private final OrderService orderService;

    public RazorpayController(
            RazorpayService razorpayService,
            OrderService orderService) {

        this.razorpayService = razorpayService;
        this.orderService = orderService;
    }

    @PostMapping("/create-order")
    public ResponseEntity<?> createOrder(
            @RequestBody OrderRequest request) {

        try {
            Order savedOrder =
                    orderService.createPendingOrder(request);

            BigDecimal amount = savedOrder.getTotalAmount();

            int amountInPaise = amount
                    .movePointRight(2)
                    .intValueExact();

            JSONObject razorpayOrder =
                    razorpayService.createOrder(amountInPaise);

            String razorpayOrderId =
                    razorpayOrder.getString("id");

            orderService.attachRazorpayOrderId(
                    savedOrder.getId(),
                    razorpayOrderId
            );

            Map<String, Object> response = new LinkedHashMap<>();

            response.put("orderId", savedOrder.getId());
            response.put("razorpayOrderId", razorpayOrderId);
            response.put("amount", amountInPaise);
            response.put("currency", "INR");
            response.put("key", razorpayService.getKeyId());
            response.put("customerName", savedOrder.getCustomerName());
            response.put("email", savedOrder.getEmail());
            response.put("mobileNumber", savedOrder.getMobileNumber());
            response.put("totalAmount", amount);

            return ResponseEntity.ok(response);

        } catch (ArithmeticException e) {
            return ResponseEntity.badRequest()
                    .body("Invalid payment amount.");

        } catch (RazorpayException e) {
    e.printStackTrace();

    return ResponseEntity.internalServerError()
            .body("Razorpay Error: " + e.getMessage());
} catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(e.getMessage());
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyPayment(
            @RequestBody PaymentVerificationRequest request) {

        try {
            if (request == null
                    || request.getOrderId() == null
                    || request.getRazorpayOrderId() == null
                    || request.getRazorpayPaymentId() == null
                    || request.getRazorpaySignature() == null) {

                return ResponseEntity.badRequest()
                        .body("Payment details are missing.");
            }

            boolean validSignature =
                    razorpayService.verifyPaymentSignature(
                            request.getRazorpayOrderId(),
                            request.getRazorpayPaymentId(),
                            request.getRazorpaySignature()
                    );

            if (!validSignature) {
                return ResponseEntity.badRequest()
                        .body("Payment verification failed.");
            }

            Order confirmedOrder =
                    orderService.markPaymentSuccessful(
                            request.getOrderId(),
                            request.getRazorpayOrderId(),
                            request.getRazorpayPaymentId()
                    );

            Map<String, Object> response = new LinkedHashMap<>();

            response.put("message", "Payment successful!");
            response.put("orderId", confirmedOrder.getId());
            response.put("totalAmount", confirmedOrder.getTotalAmount());
            response.put("paymentStatus", confirmedOrder.getPaymentStatus());
            response.put("orderStatus", confirmedOrder.getOrderStatus());

            return ResponseEntity.ok(response);

        } catch (RazorpayException e) {
            return ResponseEntity.internalServerError()
                    .body("Unable to verify payment.");

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(e.getMessage());
        }
    }

    public static class PaymentVerificationRequest {

        private Long orderId;
        private String razorpayOrderId;
        private String razorpayPaymentId;
        private String razorpaySignature;

        public Long getOrderId() {
            return orderId;
        }

        public void setOrderId(Long orderId) {
            this.orderId = orderId;
        }

        public String getRazorpayOrderId() {
            return razorpayOrderId;
        }

        public void setRazorpayOrderId(String razorpayOrderId) {
            this.razorpayOrderId = razorpayOrderId;
        }

        public String getRazorpayPaymentId() {
            return razorpayPaymentId;
        }

        public void setRazorpayPaymentId(String razorpayPaymentId) {
            this.razorpayPaymentId = razorpayPaymentId;
        }

        public String getRazorpaySignature() {
            return razorpaySignature;
        }

        public void setRazorpaySignature(String razorpaySignature) {
            this.razorpaySignature = razorpaySignature;
        }
    }
}
