package com.quickbite.dto;

import java.time.LocalDateTime;

import com.quickbite.entity.OrderStatus;

public class OrderTrackingResponse {

    private int orderId;
    private OrderStatus currentStatus;
    private LocalDateTime orderDate;

    public OrderTrackingResponse() {
    }

    public OrderTrackingResponse(
            int orderId,
            OrderStatus currentStatus,
            LocalDateTime orderDate) {

        this.orderId = orderId;
        this.currentStatus = currentStatus;
        this.orderDate = orderDate;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public OrderStatus getCurrentStatus() {
        return currentStatus;
    }

    public void setCurrentStatus(OrderStatus currentStatus) {
        this.currentStatus = currentStatus;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }
}