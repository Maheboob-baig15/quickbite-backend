package com.quickbite.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import com.quickbite.dto.PaymentRequest;
import com.quickbite.dto.PaymentResponse;
import com.quickbite.entity.Order;
import com.quickbite.repository.OrderRepository;

@Service
public class RazorpayService {

    @Value("${razorpay.key.id:}")
    private String keyId;

    @Value("${razorpay.key.secret:}")
    private String keySecret;

    private final OrderRepository orderRepository;
    private final PaymentService paymentService;
    private final JsonMapper objectMapper = JsonMapper.builder().build();
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public RazorpayService(OrderRepository orderRepository,
                           PaymentService paymentService) {
        this.orderRepository = orderRepository;
        this.paymentService = paymentService;
    }

    public Map<String, Object> createRazorpayOrder(int orderId) {
        if (keyId == null || keyId.isBlank() || keySecret == null || keySecret.isBlank()) {
            throw new RuntimeException("Razorpay test keys are not configured on the server.");
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));

        long amountInPaise = Math.round(order.getTotalAmount() * 100);
        if (amountInPaise < 100) {
            amountInPaise = 100; // Razorpay minimum is Rs. 1.00 (100 paise)
        }

        try {
            Map<String, Object> bodyMap = new HashMap<>();
            bodyMap.put("amount", amountInPaise);
            bodyMap.put("currency", "INR");
            bodyMap.put("receipt", "QB-" + order.getId());

            String jsonBody = objectMapper.writeValueAsString(bodyMap);
            String basicAuth = Base64.getEncoder()
                    .encodeToString((keyId + ":" + keySecret).getBytes(StandardCharsets.UTF_8));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.razorpay.com/v1/orders"))
                    .header("Authorization", "Basic " + basicAuth)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new RuntimeException("Razorpay order creation failed: " + response.body());
            }

            JsonNode json = objectMapper.readTree(response.body());

            Map<String, Object> result = new HashMap<>();
            result.put("razorpayOrderId", json.get("id").asString());
            result.put("amount", json.get("amount").asLong());
            result.put("currency", json.get("currency").asString());
            result.put("keyId", keyId);
            result.put("orderId", order.getId());
            return result;

        } catch (RuntimeException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new RuntimeException("Failed to contact Razorpay: " + ex.getMessage(), ex);
        }
    }

    public PaymentResponse verifyAndConfirmPayment(int orderId,
                                                   String razorpayOrderId,
                                                   String razorpayPaymentId,
                                                   String razorpaySignature) {
        if (razorpayOrderId == null || razorpayPaymentId == null || razorpaySignature == null) {
            throw new RuntimeException("Missing Razorpay payment verification fields.");
        }

        String data = razorpayOrderId + "|" + razorpayPaymentId;
        String expectedSignature = hmacSha256Hex(data, keySecret);

        if (!expectedSignature.equals(razorpaySignature)) {
            throw new RuntimeException("Payment verification failed: invalid cryptographic signature.");
        }

        // Signature verified! Record payment & auto-confirm order via PaymentService
        PaymentRequest req = new PaymentRequest();
        req.setOrderId(orderId);
        req.setPaymentMethod("Razorpay (" + razorpayPaymentId + ")");
        return paymentService.makePayment(req);
    }

    private String hmacSha256Hex(String data, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(
                    secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"
            );
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new RuntimeException("Failed to compute HMAC-SHA256 signature", e);
        }
    }
}