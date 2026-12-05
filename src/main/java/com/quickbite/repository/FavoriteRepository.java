package com.quickbite.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.quickbite.entity.Favorite;

public interface FavoriteRepository extends JpaRepository<Favorite, Integer> {
    List<Favorite> findByUser_Id(int userId);
    Optional<Favorite> findByUser_IdAndRestaurant_Id(int userId, int restaurantId);
}