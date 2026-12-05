package com.quickbite.dto;

import com.quickbite.entity.OrderStatus;

public class UpdateOrderStatusRequest {

	private OrderStatus status;

	public UpdateOrderStatusRequest() {
		
	}

	public OrderStatus getStatus() {
		return status;
	}

	public void setStatus(OrderStatus status) {
		this.status = status;
	}
	
	
	
}
