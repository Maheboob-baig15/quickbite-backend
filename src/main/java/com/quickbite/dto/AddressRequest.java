package com.quickbite.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class AddressRequest {

	@NotBlank(message = "Address is required")
	private String addressLine;
	
	@NotBlank(message = "City is required")
	private String city;
	
	@NotBlank(message = "State is required")
	private String state;
	
	@NotBlank(message = "Pincode is required")
	private String pincode;
	
	@NotNull(message = "User ID is required")
	private Integer userId;
	
	private String type = "HOME";
	
    private String name;
    
    private String mobile;
    
    private String landmark;
    
    private boolean isDefault;

   

	public AddressRequest() {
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

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}
	
	 public String getType() { return type; }
	 
	 public void setType(String type) { this.type = type; }
	 
	 public String getName() { return name; }
	 
	 public void setName(String name) { this.name = name; }
	 
	 public String getMobile() { return mobile; }
	 
	 public void setMobile(String mobile) { this.mobile = mobile; }
	 
	 public String getLandmark() { return landmark; }
	 
	 public void setLandmark(String landmark) { this.landmark = landmark; }
	 
	 public boolean isDefault() { return isDefault; }
	 
	 public void setDefault(boolean isDefault) { this.isDefault = isDefault; }
	
	
	
}
