package com.quickbite.service;

import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.quickbite.dto.RestaurantRequest;
import com.quickbite.dto.RestaurantResponse;
import com.quickbite.entity.Restaurant;
import com.quickbite.entity.User;
import com.quickbite.exception.RestaurantNotFoundException;
import com.quickbite.repository.RestaurantRepository;
import com.quickbite.repository.UserRepository;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;

    public RestaurantService(RestaurantRepository restaurantRepository,
                             UserRepository userRepository) {
        this.restaurantRepository = restaurantRepository;
        this.userRepository = userRepository;
    }

    public RestaurantResponse createRestaurant(RestaurantRequest request) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(request.getName());
        restaurant.setDescription(request.getDescription());
        restaurant.setAddress(request.getAddress());
        restaurant.setPhone(request.getPhone());
        restaurant.setCuisineType(request.getCuisineType());
        User currentUser = getLoggedInUser();
        restaurant.setOwner(currentUser);
        restaurant.setActive("ADMIN".equalsIgnoreCase(currentUser.getRole()));
        restaurant.setImageUrl(request.getImageUrl());
        restaurant.setRating(request.getRating() != null ? request.getRating() : 4.5);
        restaurant.setDeliveryTime(
                request.getDeliveryTime() != null && !request.getDeliveryTime().isBlank()
                        ? request.getDeliveryTime()
                        : "25-35 min"
        );

        // Assign the logged-in Partner/Admin as the owner
       

        Restaurant savedRestaurant = restaurantRepository.save(restaurant);
        return convertToResponse(savedRestaurant);
    }

    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll()
                .stream()
                .filter(Restaurant::isActive)
                .map(this::convertToResponse)
                .toList();
    }

    // Used by the Partner Dashboard (/partner)
    public List<RestaurantResponse> getMyRestaurants() {
        User currentUser = getLoggedInUser();
        if ("ADMIN".equalsIgnoreCase(currentUser.getRole())) {
        	return restaurantRepository.findAll()
                    .stream()
                    .map(this::convertToResponse)
                    .toList();
        }
        return restaurantRepository.findByOwner_Id(currentUser.getId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public RestaurantResponse getRestaurantById(int id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RestaurantNotFoundException("Restaurant not found with id: " + id));
        return convertToResponse(restaurant);
    }

    public List<RestaurantResponse> searchRestaurants(String query) {
        return restaurantRepository
                .findByNameContainingIgnoreCaseOrCuisineTypeContainingIgnoreCase(query, query)
                .stream()
                .filter(Restaurant::isActive)
                .map(this::convertToResponse)
                .toList();
    }

    public RestaurantResponse updateRestaurant(int id, RestaurantRequest request) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RestaurantNotFoundException("Restaurant not found with id: " + id));

        // Block other restaurant owners from editing someone else's restaurant
        verifyOwnerOrAdmin(restaurant);

        restaurant.setName(request.getName());
        restaurant.setDescription(request.getDescription());
        restaurant.setAddress(request.getAddress());
        restaurant.setPhone(request.getPhone());
        restaurant.setCuisineType(request.getCuisineType());
        restaurant.setImageUrl(request.getImageUrl());
        restaurant.setRating(request.getRating() != null ? request.getRating() : 4.5);
        restaurant.setDeliveryTime(
                request.getDeliveryTime() != null && !request.getDeliveryTime().isBlank()
                        ? request.getDeliveryTime()
                        : "25-35 min"
        );

        Restaurant updatedRestaurant = restaurantRepository.save(restaurant);
        return convertToResponse(updatedRestaurant);
    }

    public void deleteRestaurant(int id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RestaurantNotFoundException("Restaurant not found with id: " + id));

        // Block other restaurant owners from deleting someone else's restaurant
        verifyOwnerOrAdmin(restaurant);

        restaurantRepository.delete(restaurant);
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
    
    public RestaurantResponse updateRestaurantApproval(int id, boolean active) {
        User currentUser = getLoggedInUser();
        if (!"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            throw new RuntimeException("Only ADMIN can approve or suspend restaurants.");
        }
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RestaurantNotFoundException("Restaurant not found with id: " + id));
        restaurant.setActive(active);
        return convertToResponse(restaurantRepository.save(restaurant));
    }

    private RestaurantResponse convertToResponse(Restaurant restaurant) {
        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getDescription(),
                restaurant.getAddress(),
                restaurant.getPhone(),
                restaurant.getCuisineType(),
                restaurant.isActive(),
                restaurant.getImageUrl(),
                restaurant.getRating() != null ? restaurant.getRating() : 4.5,
                restaurant.getDeliveryTime() != null ? restaurant.getDeliveryTime() : "25-35 min"
        );
    }
}