package com.quickbite.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class CartItemRequest {

	@NotNull(message ="User id is required")
	private Integer userId;
	
	@NotNull(message ="Food Id is required")
	private Integer foodId;
	
	@Min(value =1, message="quantity must be at least 1")
	private int quantity;
	
	public CartItemRequest() {
		
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public Integer getFoodId() {
		return foodId;
	}

	public void setFoodId(Integer foodId) {
		this.foodId = foodId;
	}

	public int getQuantity() {
		return quantity;
	}

	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}
	
	
}

