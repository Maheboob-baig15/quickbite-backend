package com.quickbite.dto;

public class AddressResponse {

	private int id;
	private int userId;
	private String addressLine;
	private String city;
	private String state;
	private String pincode;
	private String type = "HOME";
    private String name;
    private String mobile;
    private String landmark;
    private boolean isDefault;
	
	public AddressResponse() {
	}

	public AddressResponse(int id, int userId, String 
			addressLine, String city, String state, 
			String pincode, String type, String name, 
			String mobile, String landmark,boolean isDefault) {
		super();
		this.id = id;
		this.userId = userId;
		this.addressLine = addressLine;
		this.city = city;
		this.state = state;
		this.pincode = pincode;
		this.type = type;
		this.name = name;
		this.mobile = mobile;
		this.landmark = landmark;
		this.isDefault = isDefault;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public int getUserId() {
		return userId;
	}

	public void setUserId(int userId) {
		this.userId = userId;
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
