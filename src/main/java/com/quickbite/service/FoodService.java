package com.quickbite.service;

import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.quickbite.dto.FoodRequest;
import com.quickbite.dto.FoodResponse;
import com.quickbite.entity.Food;
import com.quickbite.entity.Restaurant;
import com.quickbite.entity.User;
import com.quickbite.exception.RestaurantNotFoundException;
import com.quickbite.repository.FoodRepository;
import com.quickbite.repository.RestaurantRepository;
import com.quickbite.repository.UserRepository;

@Service
public class FoodService {

    private final FoodRepository foodRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;

    public FoodService(FoodRepository foodRepository,
                       RestaurantRepository restaurantRepository,
                       UserRepository userRepository) {
        this.foodRepository = foodRepository;
        this.restaurantRepository = restaurantRepository;
        this.userRepository = userRepository;
    }

    public FoodResponse createFood(FoodRequest request) {
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new RestaurantNotFoundException(
                        "Restaurant not found with id: " + request.getRestaurantId()));

        verifyOwnerOrAdmin(restaurant);

        Food food = new Food();
        food.setName(request.getName());
        food.setDescription(request.getDescription());
        food.setPrice(request.getPrice());
        food.setAvailable(true);
        food.setImageUrl(request.getImageUrl());
        food.setCategory(request.getCategory());
        food.setVeg(request.getVeg() != null ? request.getVeg() : true);
        food.setRestaurant(restaurant);

        Food savedFood = foodRepository.save(food);
        return convertToResponse(savedFood);
    }

    public List<FoodResponse> getAllFoods() {
        return foodRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public FoodResponse getFoodById(int id) {
        Food food = foodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Food not found with id: " + id));
        return convertToResponse(food);
    }

    public List<FoodResponse> getFoodsByRestaurantId(int restaurantId) {
        return foodRepository.findByRestaurantId(restaurantId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public List<FoodResponse> getFoodsByCategory(String category) {
        return foodRepository.findByCategoryIgnoreCase(category)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public List<FoodResponse> searchFoods(String query) {
        return foodRepository.findByNameContainingIgnoreCase(query)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public FoodResponse updateFood(int id, FoodRequest request) {
        Food food = foodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Food not found with id: " + id));

        verifyOwnerOrAdmin(food.getRestaurant());

        food.setName(request.getName());
        food.setDescription(request.getDescription());
        food.setPrice(request.getPrice());
        food.setImageUrl(request.getImageUrl());
        food.setCategory(request.getCategory());
        food.setVeg(request.getVeg() != null ? request.getVeg() : true);

        Food updatedFood = foodRepository.save(food);
        return convertToResponse(updatedFood);
    }

    public FoodResponse updateAvailability(int id, boolean available) {
        Food food = foodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Food not found with id: " + id));

        verifyOwnerOrAdmin(food.getRestaurant());

        food.setAvailable(available);
        Food updatedFood = foodRepository.save(food);
        return convertToResponse(updatedFood);
    }

    public void deleteFood(int id) {
        Food food = foodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Food not found with id: " + id));

        verifyOwnerOrAdmin(food.getRestaurant());

        foodRepository.delete(food);
    }

    private User getLoggedInUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Logged-in user not found"));
    }

    private void verifyOwnerOrAdmin(Restaurant restaurant) {
        User currentUser = getLoggedInUser();
        boolean isAdmin = "ADMIN".equalsIgnoreCase(currentUser.getRole());
        boolean isOwner = restaurant.getOwner() != null
                && restaurant.getOwner().getId() == currentUser.getId();

        if (!isAdmin && !isOwner) {
            throw new RuntimeException("Access denied: you do not own this restaurant.");
        }
    }

    private FoodResponse convertToResponse(Food food) {
        return new FoodResponse(
                food.getId(),
                food.getName(),
                food.getDescription(),
                food.getPrice(),
                food.isAvailable(),
                food.getImageUrl(),
                food.getCategory(),
                food.isVeg(),
                food.getRestaurant().getId(),
                food.getRestaurant().getName()
        );
    }
}