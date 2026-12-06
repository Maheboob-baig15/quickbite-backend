package com.quickbite.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.quickbite.service.RazorpayService;

@RestController
@RequestMapping("/api/payments/razorpay")
public class RazorpayController {

    private final RazorpayService razorpayService;

    public RazorpayController(RazorpayService razorpayService) {
        this.razorpayService = razorpayService;
    }

    @PostMapping("/create-order/{orderId}")
    public ResponseEntity<?> createOrder(@PathVariable int orderId) {
        try {
            return ResponseEntity.ok(razorpayService.createRazorpayOrder(orderId));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyPayment(@RequestBody Map<String, Object> payload) {
        try {
            int orderId = Integer.parseInt(String.valueOf(payload.get("orderId")));
            String razorpayOrderId = String.valueOf(payload.get("razorpayOrderId"));
            String razorpayPaymentId = String.valueOf(payload.get("razorpayPaymentId"));
            String razorpaySignature = String.valueOf(payload.get("razorpaySignature"));

            return ResponseEntity.ok(
                    razorpayService.verifyAndConfirmPayment(
                            orderId, razorpayOrderId, razorpayPaymentId, razorpaySignature
                    )
            );
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }
}