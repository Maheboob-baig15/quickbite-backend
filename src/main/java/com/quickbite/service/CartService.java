package com.quickbite.service;


import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.quickbite.dto.CartRequest;
import com.quickbite.dto.CartResponse;
import com.quickbite.dto.CartSummaryResponse;
import com.quickbite.dto.UpdateCartRequest;
import com.quickbite.entity.CartItem;
import com.quickbite.entity.Food;
import com.quickbite.entity.User;
import com.quickbite.repository.CartItemRepository;
import com.quickbite.repository.FoodRepository;
import com.quickbite.repository.UserRepository;

import jakarta.transaction.Transactional;


@Service
public class CartService {

	private CartItemRepository cartItemRepository;
	private UserRepository userRepository;
	private FoodRepository foodRepository;
	
	public CartService(CartItemRepository cartItemRepository,
			UserRepository userRepository,
			FoodRepository foodRepository) {
		
		  this.cartItemRepository = cartItemRepository;
	        this.userRepository = userRepository;
	        this.foodRepository = foodRepository;
	}
	
	public CartResponse addToCart(CartRequest request) {
		// Find User
		
		User user = userRepository.findById(request.getUserId())
		.orElseThrow(() -> new RuntimeException(
				"User not found with id: "
		+request.getUserId()
		)
				);
		
		// FInd Food
		
		Food food = foodRepository.findById(request.getFoodId())
		.orElseThrow(()-> new RuntimeException(
				"Food not found with id: "
		+request.getFoodId()
		)
				);
		// CHECK IF FOOD IS ALREADY AVAILABLE 
		
		Optional<CartItem> existingCartItem = 
				cartItemRepository.findByUser_IdAndFood_Id(
				user.getId(),
			    food.getId()
			    );
		
		CartItem cartItem;
		
		if(existingCartItem.isPresent()) {
			//FOOD ALREADY EXIST -> INCREASE QUANTITY
			cartItem = existingCartItem.get();
			
			cartItem.setQuantity(
					cartItem.getQuantity()
					+request.getQuantity()
					);
			
		}
		
		else {
			// NEW FOOD -> CREATE NEW CART ITEM
			
			cartItem =new CartItem();
			
			cartItem.setUser(user);
			cartItem.setFood(food);
			cartItem.setQuantity(request.getQuantity());
	
		}
		
		CartItem savedCartItem = cartItemRepository.save(cartItem);
		
		return convertToResponse(savedCartItem);
		
	}
	
	public List<CartResponse> getCartByUserId(int userId) {
		
		List<CartItem> cartItems = 
				cartItemRepository.findByUser_Id(userId);
		
		return cartItems
				.stream().map(this::convertToResponse)
				.toList();
	}
	
	public CartResponse updateCartQuantity(
	        int cartItemId,
	        UpdateCartRequest request) {

	    CartItem cartItem =
	            cartItemRepository.findById(cartItemId)
	                    .orElseThrow(() ->
	                            new RuntimeException(
	                                    "Cart item not found with id: "
	                                    + cartItemId
	                            )
	                    );

	    cartItem.setQuantity(request.getQuantity());

	    CartItem updatedCartItem =
	            cartItemRepository.save(cartItem);

	    return convertToResponse(updatedCartItem);
	}
	
	public void removeCartItem(int cartItemId) {
		CartItem cartItem = cartItemRepository
				.findById(cartItemId)
				.orElseThrow(() -> new RuntimeException(
						"Cart item not found with Id: " + cartItemId)
						);
		cartItemRepository.delete(cartItem);
	}
	
	@Transactional
	public void clearCart(int userId) {
		User user = userRepository
				.findById(userId)
				.orElseThrow(() -> new RuntimeException(
						"User not found with Id: " + userId)
						);
		cartItemRepository.deleteByUser_Id(user.getId());
	}
	
	public CartSummaryResponse getcartsummary(int userId) {
		User user = userRepository
				.findById(userId)
				.orElseThrow(() -> new RuntimeException(
						"User not found with Id: " + userId)
						);
		// GET ALL CART ITEMS BELONG TO THIS USER
		
	     List<CartItem> cartItems = cartItemRepository.findByUser_Id(userId);
	     
	  // Convert CartItem entities into CartResponse DTOs
	     List<CartResponse> cartResponses = cartItems.stream()
	     .map(this::convertToResponse)
	     .collect(Collectors.toList()
	    		 );
	     // calculate grand total 
	     double totalAmount = cartResponses
	    		 .stream().
	    		 mapToDouble(CartResponse::getTotalPrice)
	    		 .sum();
	     
	     return new CartSummaryResponse(
	    		 user.getId(),
	    		 cartResponses,
	    		 totalAmount
	    		 );
	     
	}
	
	private CartResponse convertToResponse(CartItem cartItem) {
	    Food food = cartItem.getFood();
	    double totalPrice = food.getPrice() * cartItem.getQuantity();

	    return new CartResponse(
	            cartItem.getId(),
	            cartItem.getUser().getId(),
	            food.getId(),
	            food.getName(),
	            food.getPrice(),
	            cartItem.getQuantity(),
	            totalPrice,
	            food.getImageUrl(),
	            food.getRestaurant() != null ? food.getRestaurant().getName() : ""
	    );
	}
	
}
