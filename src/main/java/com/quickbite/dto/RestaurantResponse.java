package com.quickbite.dto;

public class RestaurantResponse {

    private int id;
    private String name;
    private String description;
    private String address;
    private String phone;
    private String cuisineType;
    private boolean active;
    private String imageUrl;
    private Double rating;
    private String deliveryTime;

    public RestaurantResponse() {}

    public RestaurantResponse(int id, String name, String description,
                              String address, String phone, String cuisineType,
                              boolean active, String imageUrl, Double rating,
                              String deliveryTime) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.address = address;
        this.phone = phone;
        this.cuisineType = cuisineType;
        this.active = active;
        this.imageUrl = imageUrl;
        this.rating = rating;
        this.deliveryTime = deliveryTime;
    }

    public int getId() { return id; }
    
    public String getName() { return name; }
    
    public String getDescription() { return description; }
    
    public String getAddress() { return address; }
    
    public String getPhone() { return phone; }
    
    public String getCuisineType() { return cuisineType; }
    
    public boolean isActive() { return active; }
    
    public String getImageUrl() { return imageUrl; }
    
    public Double getRating() { return rating; }
    
    public String getDeliveryTime() { return deliveryTime; }
}