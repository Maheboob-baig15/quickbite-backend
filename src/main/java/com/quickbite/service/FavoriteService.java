package com.quickbite.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.quickbite.dto.RestaurantResponse;
import com.quickbite.entity.Favorite;
import com.quickbite.entity.Restaurant;
import com.quickbite.entity.User;
import com.quickbite.exception.RestaurantNotFoundException;
import com.quickbite.repository.FavoriteRepository;
import com.quickbite.repository.RestaurantRepository;
import com.quickbite.repository.UserRepository;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;

    public FavoriteService(FavoriteRepository favoriteRepository,
                           RestaurantRepository restaurantRepository,
                           UserRepository userRepository) {
        this.favoriteRepository = favoriteRepository;
        this.restaurantRepository = restaurantRepository;
        this.userRepository = userRepository;
    }

    public Map<String, Object> toggleFavorite(int restaurantId) {
        User user = getLoggedInUser();
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RestaurantNotFoundException("Restaurant not found with id: " + restaurantId));

        Optional<Favorite> existing = favoriteRepository
                .findByUser_IdAndRestaurant_Id(user.getId(), restaurantId);

        if (existing.isPresent()) {
            favoriteRepository.delete(existing.get());
            return Map.of("restaurantId", restaurantId, "favorited", false);
        }

        favoriteRepository.save(new Favorite(user, restaurant));
        return Map.of("restaurantId", restaurantId, "favorited", true);
    }

    public List<RestaurantResponse> getMyFavorites() {
        User user = getLoggedInUser();
        return favoriteRepository.findByUser_Id(user.getId())
                .stream()
                .map(fav -> convertToResponse(fav.getRestaurant()))
                .toList();
    }

    private User getLoggedInUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Logged-in user not found"));
    }

    private RestaurantResponse convertToResponse(Restaurant r) {
        return new RestaurantResponse(
                r.getId(),
                r.getName(),
                r.getDescription(),
                r.getAddress(),
                r.getPhone(),
                r.getCuisineType(),
                r.isActive(),
                r.getImageUrl(),
                r.getRating() != null ? r.getRating() : 4.5,
                r.getDeliveryTime() != null ? r.getDeliveryTime() : "25-35 min"
        );
    }
}