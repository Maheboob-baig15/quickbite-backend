package com.quickbite.service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.quickbite.entity.Coupon;
import com.quickbite.repository.CouponRepository;

@Service
public class CouponService {

    private final CouponRepository couponRepository;

    public CouponService(CouponRepository couponRepository) {
        this.couponRepository = couponRepository;
    }

    public List<Coupon> getAllCoupons() {
        return couponRepository.findAll();
    }

    public List<Coupon> getActiveCoupons() {
        LocalDate today = LocalDate.now();
        return couponRepository.findByActiveTrue()
                .stream()
                .filter(c -> c.getExpiryDate() == null || !c.getExpiryDate().isBefore(today))
                .toList();
    }

    public Coupon createCoupon(Coupon coupon) {
        String normalizedCode = coupon.getCode().trim().toUpperCase();
        if (couponRepository.findByCodeIgnoreCase(normalizedCode).isPresent()) {
            throw new RuntimeException("Coupon code already exists: " + normalizedCode);
        }
        coupon.setCode(normalizedCode);
        coupon.setDiscountType(
                "PERCENTAGE".equalsIgnoreCase(coupon.getDiscountType()) ? "PERCENTAGE" : "FLAT"
        );
        if (coupon.getMinOrderAmount() == null) {
            coupon.setMinOrderAmount(0.0);
        }
        coupon.setActive(true);
        return couponRepository.save(coupon);
    }

    public Coupon toggleCoupon(int id) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Coupon not found with id: " + id));
        coupon.setActive(!coupon.isActive());
        return couponRepository.save(coupon);
    }

    public void deleteCoupon(int id) {
        couponRepository.deleteById(id);
    }

    /**
     * Validates a coupon against an order subtotal and returns the calculated discount.
     */
    public double calculateDiscount(String code, double orderAmount) {
        if (code == null || code.isBlank()) {
            return 0.0;
        }

        Coupon coupon = couponRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new RuntimeException("Invalid promo code."));

        if (!coupon.isActive()) {
            throw new RuntimeException("This promo code is no longer active.");
        }

        if (coupon.getExpiryDate() != null && coupon.getExpiryDate().isBefore(LocalDate.now())) {
            throw new RuntimeException("This promo code has expired.");
        }

        double minOrder = coupon.getMinOrderAmount() != null ? coupon.getMinOrderAmount() : 0.0;
        if (orderAmount < minOrder) {
            throw new RuntimeException(
                    "Minimum order of Rs. " + Math.round(minOrder) + " required for " + coupon.getCode()
            );
        }

        double discount;
        if ("PERCENTAGE".equalsIgnoreCase(coupon.getDiscountType())) {
            discount = (orderAmount * coupon.getDiscountValue()) / 100.0;
            if (coupon.getMaxDiscountAmount() != null && coupon.getMaxDiscountAmount() > 0) {
                discount = Math.min(discount, coupon.getMaxDiscountAmount());
            }
        } else {
            discount = coupon.getDiscountValue();
        }

        // Discount can never exceed the order subtotal
        discount = Math.min(discount, orderAmount);
        return Math.round(discount * 100.0) / 100.0;
    }

    public Map<String, Object> validateCoupon(String code, double orderAmount) {
        double discount = calculateDiscount(code, orderAmount);
        double finalAmount = Math.max(0.0, Math.round((orderAmount - discount) * 100.0) / 100.0);

        Map<String, Object> result = new HashMap<>();
        result.put("valid", true);
        result.put("code", code.trim().toUpperCase());
        result.put("discountAmount", discount);
        result.put("finalAmount", finalAmount);
        result.put("message", "Promo code applied! You saved Rs. " + Math.round(discount));
        return result;
    }
}