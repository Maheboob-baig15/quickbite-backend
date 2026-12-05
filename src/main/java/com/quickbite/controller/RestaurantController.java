package com.quickbite.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.quickbite.dto.RestaurantRequest;
import com.quickbite.dto.RestaurantResponse;
import com.quickbite.service.RestaurantService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(
            RestaurantService restaurantService) {

        this.restaurantService = restaurantService;
    }

    // CREATE
    @PostMapping
    public ResponseEntity<RestaurantResponse> createRestaurant(
            @Valid @RequestBody RestaurantRequest request) {

        RestaurantResponse response =
                restaurantService.createRestaurant(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // GET ALL
    @GetMapping
    public ResponseEntity<List<RestaurantResponse>>
            getAllRestaurants() {

        return ResponseEntity.ok(
                restaurantService.getAllRestaurants()
        );
    }

    // GET MY RESTAURANTS (Partner Dashboard)
    @GetMapping("/my")
    public ResponseEntity<List<RestaurantResponse>> getMyRestaurants() {
        return ResponseEntity.ok(
                restaurantService.getMyRestaurants()
        );
    }

    // SEARCH
    @GetMapping("/search")
    public ResponseEntity<?> searchRestaurants(@RequestParam String query) {
        return ResponseEntity.ok(restaurantService.searchRestaurants(query));
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse>
            getRestaurantById(
                    @PathVariable int id) {

        return ResponseEntity.ok(
                restaurantService.getRestaurantById(id)
        );
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<RestaurantResponse> updateRestaurant(
            @PathVariable int id,
            @Valid @RequestBody RestaurantRequest request) {

        return ResponseEntity.ok(
                restaurantService.updateRestaurant(id, request)
        );
    }

    // DELETE RESTAURANT
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRestaurant(
            @PathVariable int id) {

        restaurantService.deleteRestaurant(id);

        return ResponseEntity.noContent().build();
    }
    
 // APPROVE / SUSPEND RESTAURANT (Admin Only)
    @PatchMapping("/{id}/approve")
    public ResponseEntity<RestaurantResponse> updateRestaurantApproval(
            @PathVariable int id,
            @RequestBody Map<String, Boolean> payload) {
        boolean active = Boolean.TRUE.equals(payload.get("active"));
        return ResponseEntity.ok(restaurantService.updateRestaurantApproval(id, active));
    }
}