package com.quickbite.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.quickbite.entity.Restaurant;
import com.quickbite.entity.Review;

public interface ReviewRepository extends JpaRepository<Review, Integer> {

    List<Review> findByRestaurant_IdOrderByCreatedAtDesc(int restaurantId);

    List<Review> findByUser_Id(int userId);

    boolean existsByOrder_Id(int orderId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.restaurant.id = :restaurantId")
    Double findAverageRatingByRestaurantId(@Param("restaurantId") int restaurantId);

    @Query("SELECT DISTINCT oi.food.restaurant FROM OrderItem oi WHERE oi.order.id = :orderId")
    List<Restaurant> findRestaurantsByOrderId(@Param("orderId") int orderId);
}