package com.quickbite.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.quickbite.entity.Order;
import com.quickbite.entity.OrderStatus;
import com.quickbite.entity.Restaurant;
import com.quickbite.entity.Review;
import com.quickbite.entity.User;
import com.quickbite.repository.OrderRepository;
import com.quickbite.repository.RestaurantRepository;
import com.quickbite.repository.ReviewRepository;
import com.quickbite.repository.UserRepository;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final OrderRepository orderRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;

    public ReviewService(ReviewRepository reviewRepository,
                         OrderRepository orderRepository,
                         RestaurantRepository restaurantRepository,
                         UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.orderRepository = orderRepository;
        this.restaurantRepository = restaurantRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Map<String, Object> submitReview(int orderId, int rating, String comment) {
        if (rating < 1 || rating > 5) {
            throw new RuntimeException("Rating must be between 1 and 5 stars.");
        }

        User currentUser = getLoggedInUser();

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));

        if (order.getUser().getId() != currentUser.getId()) {
            throw new RuntimeException("You can only review your own orders.");
        }

        if (order.getStatus() != OrderStatus.DELIVERED) {
            throw new RuntimeException("You can only review delivered orders.");
        }

        if (reviewRepository.existsByOrder_Id(orderId)) {
            throw new RuntimeException("You have already reviewed this order.");
        }

        List<Restaurant> restaurants = reviewRepository.findRestaurantsByOrderId(orderId);
        if (restaurants.isEmpty()) {
            throw new RuntimeException("No restaurant found for this order.");
        }
        Restaurant restaurant = restaurants.get(0);

        Review review = new Review();
        review.setUser(currentUser);
        review.setRestaurant(restaurant);
        review.setOrder(order);
        review.setRating(rating);
        review.setComment(comment != null ? comment.trim() : "");
        review.setCreatedAt(LocalDateTime.now());

        Review saved = reviewRepository.save(review);

        // Recalculate and update the restaurant's live average rating
        Double avgRating = reviewRepository.findAverageRatingByRestaurantId(restaurant.getId());
        if (avgRating != null) {
            double rounded = Math.round(avgRating * 10.0) / 10.0;
            restaurant.setRating(rounded);
            restaurantRepository.save(restaurant);
        }

        return toMap(saved);
    }

    public List<Map<String, Object>> getReviewsByRestaurant(int restaurantId) {
        return reviewRepository.findByRestaurant_IdOrderByCreatedAtDesc(restaurantId)
                .stream()
                .map(this::toMap)
                .toList();
    }

    public List<Integer> getMyReviewedOrderIds() {
        User currentUser = getLoggedInUser();
        return reviewRepository.findByUser_Id(currentUser.getId())
                .stream()
                .map(r -> r.getOrder().getId())
                .toList();
    }

    private User getLoggedInUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Logged-in user not found"));
    }

    private Map<String, Object> toMap(Review r) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", r.getId());
        map.put("orderId", r.getOrder().getId());
        map.put("restaurantId", r.getRestaurant().getId());
        map.put("restaurantName", r.getRestaurant().getName());
        map.put("userName", r.getUser().getName());
        map.put("rating", r.getRating());
        map.put("comment", r.getComment());
        map.put("createdAt", r.getCreatedAt());
        return map;
    }
}