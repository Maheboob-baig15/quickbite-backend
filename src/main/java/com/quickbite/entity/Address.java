package com.quickbite.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Address {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	
	private String addressLine;
	
	private String city;
	
	private String state;
	
	private String pincode;
	
	@ManyToOne
	@JoinColumn(name="user_id")
	private User user;
	
	private String type = "HOME";
    
	private String name;
    
	private String mobile;
    
	private String landmark;
    
	private boolean isDefault;

	public Address() {
		super();
	}

	public Address(int id, String addressLine, String city, String state, String pincode, User user) {
		super();
		this.id = id;
		this.addressLine = addressLine;
		this.city = city;
		this.state = state;
		this.pincode = pincode;
		this.user = user;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getAddressLine() {
		return addressLine;
	}

	public void setAddressLine(String addressLine) {
		this.addressLine = addressLine;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}

	public String getPincode() {
		return pincode;
	}

	public void setPincode(String pincode) {
		this.pincode = pincode;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}
	
	public String getType() { 
		return type; 
		}
	
    public void setType(String type) { 
      	this.type = type; 
    	}
    
    public String getName() { return name; }
    
    public void setName(String name) { this.name = name; }
    
    public String getMobile() { return mobile; }
    
    public void setMobile(String mobile) { this.mobile = mobile; }
    
    public String getLandmark() { return landmark; }
    
    public void setLandmark(String landmark) { this.landmark = landmark; }
    
    public boolean isDefault() { return isDefault; }
    
    public void setDefault(boolean isDefault) { this.isDefault = isDefault; }
	
	
}
