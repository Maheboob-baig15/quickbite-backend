package com.quickbite.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.quickbite.entity.Restaurant;

public interface RestaurantRepository extends JpaRepository<Restaurant, Integer> {
    List<Restaurant> findByNameContainingIgnoreCaseOrCuisineTypeContainingIgnoreCase(
            String name, String cuisineType);
    List<Restaurant> findByOwner_Id(int ownerId);
}