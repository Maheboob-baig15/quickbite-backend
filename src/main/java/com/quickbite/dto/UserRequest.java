package com.quickbite.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UserRequest {

	@NotBlank(message = "Name is required")
	@Size(min=2, max=100, message="Name must be between 2 to 100 charatcters")
	private String name;
	
	@NotBlank(message ="Email is required")
	@Email(message ="Enter a valid email address")
	private String email;
	
	@NotBlank(message="phone number is required")
	private String phone;
	
	@NotBlank(message="password is required")
	@Size(min=8, message="Password must contain at least 8 characters")
	private String password;
	
	private String role;

	public UserRequest() {
		super();
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}
	
	public String getRole() {
	    return role;
	}

	public void setRole(String role) {
	    this.role = role;
	}
	
}
