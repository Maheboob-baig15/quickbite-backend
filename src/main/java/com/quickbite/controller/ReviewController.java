package com.quickbite.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.quickbite.service.ReviewService;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    // Public: anyone can read reviews on a restaurant page
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List> getRestaurantReviews(@PathVariable int restaurantId) {
        return ResponseEntity.ok(reviewService.getReviewsByRestaurant(restaurantId));
    }

    // Authenticated: returns list of order IDs already reviewed by the logged-in user
    @GetMapping("/my-orders")
    public ResponseEntity<List<Integer>> getMyReviewedOrders() {
        return ResponseEntity.ok(reviewService.getMyReviewedOrderIds());
    }

    // Authenticated: submit a verified review for a DELIVERED order
    @PostMapping
    public ResponseEntity<?> submitReview(@RequestBody Map<String, Object> payload) {
        try {
            int orderId = Integer.parseInt(String.valueOf(payload.get("orderId")));
            int rating = Integer.parseInt(String.valueOf(payload.get("rating")));
            String comment = payload.get("comment") != null ? String.valueOf(payload.get("comment")) : "";
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(reviewService.submitReview(orderId, rating, comment));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }
}