package com.quickbite.dto;

public class CartItemResponse {

    private int id;
    private int quantity;

    private int userId;
    private String userName;

    private int foodId;
    private String foodName;
    private double price;

    public CartItemResponse(
            int id,
            int quantity,
            int userId,
            String userName,
            int foodId,
            String foodName,
            double price) {

        this.id = id;
        this.quantity = quantity;
        this.userId = userId;
        this.userName = userName;
        this.foodId = foodId;
        this.foodName = foodName;
        this.price = price;
    }

    public int getId() {
        return id;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public int getFoodId() {
        return foodId;
    }

    public String getFoodName() {
        return foodName;
    }

    public double getPrice() {
        return price;
    }
}