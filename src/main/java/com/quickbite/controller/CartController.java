package com.quickbite.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;

import com.quickbite.dto.CartRequest;
import com.quickbite.dto.CartResponse;
import com.quickbite.dto.CartSummaryResponse;
import com.quickbite.dto.UpdateCartRequest;
import com.quickbite.service.CartService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cart")
public class CartController {
        private final CartService  cartService;

		public CartController(CartService cartService) {
			this.cartService = cartService;
		}
		
		 @PostMapping
		 public ResponseEntity<CartResponse> addToCart(@Valid @RequestBody CartRequest request) {
			 CartResponse response = cartService.addToCart(request);
			 
			 return ResponseEntity
					 .status(HttpStatus.CREATED)
					 .body(response);
		 }
        
		 @GetMapping("/user/{userId}")
		 public ResponseEntity<List<CartResponse>> getCartByUserId(
		         @PathVariable int userId) {

		     return ResponseEntity.ok(
		             cartService.getCartByUserId(userId)
		     );
		 }
		 
		 @PutMapping("/{cartItemId}")
		 public ResponseEntity<CartResponse> updateCartQuantity(@PathVariable int cartItemId,
				 @Valid @RequestBody UpdateCartRequest request) {
			 
			 CartResponse response = cartService
					 .updateCartQuantity(cartItemId, request);
			 
			 return ResponseEntity.ok(response);
		 }
		 
		 @DeleteMapping("/{cartItemId}")
		 public ResponseEntity<CartResponse> removeCartItem(@PathVariable int cartItemId){
			 cartService.removeCartItem(cartItemId);
			 
			 return ResponseEntity.noContent().build();
			 
		 }
		 
		 @DeleteMapping("/user/{userId}")
		 public ResponseEntity<String> clearCart(
				 @PathVariable int userId){
			 
			 cartService.clearCart(userId);
			 
			 return ResponseEntity.ok("Cart cleared Successfully");
			 
		 }
        
		 @GetMapping("/{userId}/summary")
		 public ResponseEntity<CartSummaryResponse> getCartSummary(
				 @PathVariable int userId){
			 CartSummaryResponse response = cartService.getcartsummary(userId);
			 
			 return ResponseEntity.ok(response);
		 }
	
}
