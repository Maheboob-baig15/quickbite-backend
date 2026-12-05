package com.quickbite.dto;

import java.time.LocalDateTime;

import com.quickbite.enums.PaymentStatus;

public class PaymentResponse {

	private int paymentId;
	private int orderId;
	private double amount;
	private String paymentMethod;
	private PaymentStatus status;
	private LocalDateTime paymentDate;
	
	 public PaymentResponse() {
	    }

	 public PaymentResponse(int paymentId, int orderId, double amount, String paymentMethod, PaymentStatus status,
			LocalDateTime paymentDate) {
		super();
		this.paymentId = paymentId;
		this.orderId = orderId;
		this.amount = amount;
		this.paymentMethod = paymentMethod;
		this.status = status;
		this.paymentDate = paymentDate;
	 }

	 public int getPaymentId() {
		 return paymentId;
	 }

	 public void setPaymentId(int paymentId) {
		 this.paymentId = paymentId;
	 }

	 public int getOrderId() {
		 return orderId;
	 }

	 public void setOrderId(int orderId) {
		 this.orderId = orderId;
	 }

	 public double getAmount() {
		 return amount;
	 }

	 public void setAmount(double amount) {
		 this.amount = amount;
	 }

	 public String getPaymentMethod() {
		 return paymentMethod;
	 }

	 public void setPaymentMethod(String paymentMethod) {
		 this.paymentMethod = paymentMethod;
	 }

	 public PaymentStatus getStatus() {
		 return status;
	 }

	 public void setStatus(PaymentStatus status) {
		 this.status = status;
	 }

	 public LocalDateTime getPaymentDate() {
		 return paymentDate;
	 }

	 public void setPaymentDate(LocalDateTime paymentDate) {
		 this.paymentDate = paymentDate;
	 }
	 
	 
	
}
