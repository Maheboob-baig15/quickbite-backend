package com.quickbite.dto;

public class LoginResponse {

    private String token;
    private String tokenType;
    private int userId;
    private String name;
    private String email;
    private String phone;
    private String role;

    public LoginResponse() {}

    public LoginResponse(String token, String tokenType, int userId,
                         String name, String email, String phone, String role) {
        this.token = token;
        this.tokenType = tokenType;
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.role = role;
    }

    public String getToken() { return token; }
    
    public void setToken(String token) { this.token = token; }
    
    public String getTokenType() { return tokenType; }
    
    public void setTokenType(String tokenType) { this.tokenType = tokenType; }
    
    public int getUserId() { return userId; }
    
    public void setUserId(int userId) { this.userId = userId; }
    
    public String getName() { return name; }
    
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    
    public void setEmail(String email) { this.email = email; }
    
    public String getPhone() { return phone; }
    
    public void setPhone(String phone) { this.phone = phone; }
    
    public String getRole() { return role; }
    
    public void setRole(String role) { this.role = role; }
}