package com.quickbite.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Entity
@Table(name = "orders")
public class Order {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	
	@ManyToOne
	@JoinColumn(name ="user_id")
	private User user;
	
	private double totalAmount;
	
	private LocalDateTime orderDate;
	
	@Enumerated(EnumType.STRING)
	@Column(columnDefinition = "VARCHAR(50)")
	private OrderStatus status;
	
	@ManyToOne
	@JoinColumn(name = "address_id")
	private Address address;
	
	private Double riderLat;
    private Double riderLng;
    
    private String couponCode;
    private Double discountAmount = 0.0;

   


	public Order() {
		
	}
	
	 public String getCouponCode() {
		 return couponCode; 
		 }
	 public void setCouponCode(String couponCode) { 
		 this.couponCode = couponCode;
		 }

	 public Double getDiscountAmount() { 
		 return discountAmount; 
		 }
	 public void setDiscountAmount(Double discountAmount) { 
		 this.discountAmount = discountAmount;
		 }

	
    public Double getRiderLat() { 
    	return riderLat; 
    	}
    public void setRiderLat(Double riderLat) {
    	this.riderLat = riderLat; 
    	}

    public Double getRiderLng() {
    	return riderLng; 
    	}
    public void setRiderLng(Double riderLng) { 
    	this.riderLng = riderLng;
    	}

	public Address getAddress() {
		return address;
	}

	public void setAddress(Address address) {
		this.address = address;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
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
	
	
}
