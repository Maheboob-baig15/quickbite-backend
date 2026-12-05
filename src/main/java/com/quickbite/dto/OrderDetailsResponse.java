package com.quickbite.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.quickbite.entity.OrderStatus;

public class OrderDetailsResponse {

    private int orderId;
    private int userId;
    private double totalAmount;
    private LocalDateTime orderDate;
    private OrderStatus status;

    private List<OrderItemResponse> items;

    public OrderDetailsResponse() {
    }

    public OrderDetailsResponse(
            int orderId,
            int userId,
            double totalAmount,
            LocalDateTime orderDate,
            OrderStatus status,
            List<OrderItemResponse> items) {

        this.orderId = orderId;
        this.userId = userId;
        this.totalAmount = totalAmount;
        this.orderDate = orderDate;
        this.status = status;
        this.items = items;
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

    public List<OrderItemResponse> getItems() {
        return items;
    }

    public void setItems(List<OrderItemResponse> items) {
        this.items = items;
    }
}