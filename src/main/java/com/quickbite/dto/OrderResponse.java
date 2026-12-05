package com.quickbite.dto;

import java.time.LocalDateTime;

import com.quickbite.entity.OrderStatus;

public class OrderResponse {

	private int orderId;
	private int userId;
	private double totalAmount;
	private LocalDateTime orderDate;
	private OrderStatus status;
	
	public OrderResponse() {
		
	}

	public OrderResponse(int orderId, int userId, double totalAmount, LocalDateTime orderDate, OrderStatus status) {
		super();
		this.orderId = orderId;
		this.userId = userId;
		this.totalAmount = totalAmount;
		this.orderDate = orderDate;
		this.status = status;
	}

	public int getOrderId() {
		return orderId;
	}

	public void setOrderId(int orderId) {
		this.orderId = orderId;
	}

	public int getUserId() {
		return userId;
	}

	public void setUserId(int userId) {
		this.userId = userId;
	}

	public double getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(double totalAmount) {
		this.totalAmount = totalAmount;
	}

	public LocalDateTime getOrderDate() {
		return orderDate;
	}

	public void setOrderDate(LocalDateTime orderDate) {
		this.orderDate = orderDate;
	}

	public OrderStatus getStatus() {
		return status;
	}

	public void setStatus(OrderStatus status) {
		this.status = status;
	}
	
	
	
	
}
