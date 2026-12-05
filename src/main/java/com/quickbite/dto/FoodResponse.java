package com.quickbite.dto;

public class FoodResponse {

    private int id;
    private String name;
    private String description;
    private Double price;
    private boolean available;
    private String imageUrl;
    private String category;
    private boolean veg;
    private int restaurantId;
    private String restaurantName;

    public FoodResponse(int id, String name, String description, Double price,
                        boolean available, String imageUrl, String category,
                        boolean veg, int restaurantId, String restaurantName) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.available = available;
        this.imageUrl = imageUrl;
        this.category = category;
        this.veg = veg;
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Double getPrice() { return price; }
    public boolean isAvailable() { return available; }
    public String getImageUrl() { return imageUrl; }
    public String getCategory() { return category; }
    public boolean isVeg() { return veg; }
    public int getRestaurantId() { return restaurantId; }
    public String getRestaurantName() { return restaurantName; }
}