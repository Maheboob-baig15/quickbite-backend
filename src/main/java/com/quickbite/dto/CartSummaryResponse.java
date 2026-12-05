package com.quickbite.dto;

import java.util.List;

public class CartSummaryResponse {
	private int user_id;
	
	private List<CartResponse> items;
	
	private double totalAmount;

	public CartSummaryResponse() {
		super();
	}

	public CartSummaryResponse(int user_id, List<CartResponse> items, double totalAmount) {
		super();
		this.user_id = user_id;
		this.items = items;
		this.totalAmount = totalAmount;
	}

	public int getUser_id() {
		return user_id;
	}

	public void setUser_id(int user_id) {
		this.user_id = user_id;
	}

	public List<CartResponse> getItems() {
		return items;
	}

	public void setItems(List<CartResponse> items) {
		this.items = items;
	}

	public double getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(double totalAmount) {
		this.totalAmount = totalAmount;
	}
	
	

}
