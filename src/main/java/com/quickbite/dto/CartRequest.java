package com.quickbite.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class CartRequest {

	@NotNull(message="User ID is required")
	private Integer userId;
	
	@NotNull(message = "Food Id is required")
	private Integer foodId;
	
	
	@Min(value = 1, message = "Quantity must be greater than 0")
	private Integer quantity;

	public CartRequest() {
		super();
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

	public Integer getQuantity() {
		return quantity;
	}

	public void setQuantity(Integer quantity) {
		this.quantity = quantity;
	}

	
	
	
}
