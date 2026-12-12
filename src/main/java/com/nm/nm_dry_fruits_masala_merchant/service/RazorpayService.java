
package com.nm.nm_dry_fruits_masala_merchant.service;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.razorpay.Utils;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;

@Service
public class RazorpayService {

    @Value("${razorpay.key-id}")
    private String keyId;

    @Value("${razorpay.key-secret}")
    private String keySecret;

    // Return public Razorpay Key ID for frontend checkout
    public String getKeyId() {
        return keyId;
    }

    // Create Razorpay payment order
    public JSONObject createOrder(int amountInPaise)
            throws RazorpayException {

        if (keyId == null || keyId.isBlank()
                || keySecret == null || keySecret.isBlank()) {
            throw new IllegalArgumentException(
                    "Razorpay API keys are not configured. Set RAZORPAY_KEY_ID and RAZORPAY_KEY_SECRET environment variables.");
        }

        if (amountInPaise < 100) {
            throw new IllegalArgumentException(
                    "Minimum payment amount is ₹1.");
        }

        RazorpayClient razorpayClient =
                new RazorpayClient(keyId, keySecret);

        JSONObject orderRequest = new JSONObject();

        orderRequest.put("amount", amountInPaise);
        orderRequest.put("currency", "INR");
        orderRequest.put(
                "receipt",
                "nm_receipt_" + System.currentTimeMillis()
        );

        Order order = razorpayClient.orders.create(orderRequest);

        return order.toJson();
    }

    // Verify Razorpay payment signature
    public boolean verifyPaymentSignature(
            String orderId,
            String paymentId,
            String signature) throws RazorpayException {

        if (orderId == null || paymentId == null || signature == null
                || orderId.isBlank()
                || paymentId.isBlank()
                || signature.isBlank()) {

            return false;
        }

        JSONObject options = new JSONObject();

        options.put("razorpay_order_id", orderId);
        options.put("razorpay_payment_id", paymentId);
        options.put("razorpay_signature", signature);

        return Utils.verifyPaymentSignature(options, keySecret);
    }
    
}
