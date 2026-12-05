package com.quickbite.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.quickbite.entity.CartItem;

public interface CartItemRepository
        extends JpaRepository<CartItem, Integer> {

    List<CartItem> findByUser_Id(int userId);

    Optional<CartItem> findByUser_IdAndFood_Id(
            int userId,
            int foodId
    );
    void deleteByUser_Id(int userId);
}