package com.quickbite.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.quickbite.entity.Food;

@Repository
public interface FoodRepository extends JpaRepository<Food, Integer> {
    List<Food> findByRestaurantId(int restaurantId);
    List<Food> findByCategoryIgnoreCase(String category);
    List<Food> findByNameContainingIgnoreCase(String name);
}