package com.quickbite.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.quickbite.dto.AvailabilityRequest;
import com.quickbite.dto.FoodRequest;
import com.quickbite.dto.FoodResponse;
import com.quickbite.service.FoodService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/foods")
public class FoodController {

    private final FoodService foodService;

    public FoodController(FoodService foodService) {
        this.foodService = foodService;
    }

    @PostMapping
    public ResponseEntity<FoodResponse> createFood(
            @Valid @RequestBody FoodRequest request) {

        FoodResponse response =
                foodService.createFood(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    
    
 // GET ALL FOODS
    @GetMapping
    public ResponseEntity<List<FoodResponse>> getAllFoods() {

        return ResponseEntity.ok(
                foodService.getAllFoods()
        );
    }
    // Get Food By id
    @GetMapping("/{id}")
    public ResponseEntity<FoodResponse> getFoodById(@PathVariable int id) {
    	
    	     return ResponseEntity.ok(foodService.getFoodById(id)
    	    		 );
    	
    }
    
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<FoodResponse>> getFoodsByRestaurantId(
    		@PathVariable int restaurantId) {
    	
    	     return ResponseEntity.ok(
    	    		 foodService.getFoodsByRestaurantId(
    	    				 restaurantId) 
    	    		 );
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<FoodResponse> updateFood(
    		@PathVariable int id, 
    		@Valid @RequestBody FoodRequest request) {
    	
    	      FoodResponse response = foodService.updateFood(id, request);
    	      
    	      return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFood(@PathVariable int id) {
    	          foodService.deleteFood(id);
    	          
    	          return ResponseEntity.ok("Food deleted successfully");
    }
    
    @PatchMapping("/{id}/availability")
    public ResponseEntity<FoodResponse> updateFoodAvailability(
            @PathVariable int id,
            @RequestBody AvailabilityRequest request) {

        FoodResponse response =
                foodService.updateAvailability(
                        id,
                        request.isAvailable()
                );

        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/category/{category}")
    public ResponseEntity<?> getFoodsByCategory(@PathVariable String category) {
        return ResponseEntity.ok(foodService.getFoodsByCategory(category));
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchFoods(@RequestParam String query) {
        return ResponseEntity.ok(foodService.searchFoods(query));
    }
    
    
    
    
    
}