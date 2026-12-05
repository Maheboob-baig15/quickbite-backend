package com.quickbite.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.quickbite.entity.Coupon;
import com.quickbite.service.CouponService;

@RestController
@RequestMapping("/api/coupons")
public class CouponController {

    private final CouponService couponService;

    public CouponController(CouponService couponService) {
        this.couponService = couponService;
    }

    // Customers see available active coupons on Checkout
    @GetMapping("/active")
    public ResponseEntity<List<Coupon>> getActiveCoupons() {
        return ResponseEntity.ok(couponService.getActiveCoupons());
    }

    // Validate & preview discount on Checkout
    @PostMapping("/validate")
    public ResponseEntity<?> validateCoupon(@RequestBody Map<String, Object> payload) {
        try {
            String code = String.valueOf(payload.getOrDefault("code", ""));
            double orderAmount = Double.parseDouble(String.valueOf(payload.getOrDefault("orderAmount", "0")));
            return ResponseEntity.ok(couponService.validateCoupon(code, orderAmount));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(Map.of("valid", false, "message", ex.getMessage()));
        }
    }

    // Admin: list all coupons (including inactive/expired)
    @GetMapping
    public ResponseEntity<List<Coupon>> getAllCoupons() {
        return ResponseEntity.ok(couponService.getAllCoupons());
    }

    // Admin: create a new coupon
    @PostMapping
    public ResponseEntity<?> createCoupon(@RequestBody Coupon coupon) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(couponService.createCoupon(coupon));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }

    // Admin: toggle active/inactive
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<Coupon> toggleCoupon(@PathVariable int id) {
        return ResponseEntity.ok(couponService.toggleCoupon(id));
    }

    // Admin: delete coupon
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCoupon(@PathVariable int id) {
        couponService.deleteCoupon(id);
        return ResponseEntity.noContent().build();
    }
}