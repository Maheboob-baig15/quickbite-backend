package com.quickbite.service;

import java.time.LocalDateTime;
import com.quickbite.entity.OrderStatus;

import org.springframework.stereotype.Service;

import com.quickbite.dto.PaymentRequest;
import com.quickbite.dto.PaymentResponse;
import com.quickbite.entity.Order;
import com.quickbite.entity.Payment;
import com.quickbite.enums.PaymentStatus;
import com.quickbite.repository.OrderRepository;
import com.quickbite.repository.PaymentRepository;

import jakarta.transaction.Transactional;

@Service
public class PaymentService {

	private final PaymentRepository paymentRepository;
	private final OrderRepository orderRepository;
	
	public PaymentService(PaymentRepository paymentRepository, OrderRepository orderRepository) {
		super();
		this.paymentRepository = paymentRepository;
		this.orderRepository = orderRepository;
	}
	
	@Transactional
	public PaymentResponse makePayment(PaymentRequest request) {
		
		// step 1: find the order
		Order order = orderRepository.findById(request.getOrderId())
		.orElseThrow(() -> new RuntimeException(
				"Order not found with Id: "+ request.getOrderId()));
		
		// step 2: check if payment already exists
		if(paymentRepository.findByOrder_Id(order.getId()).isPresent()){
			throw new RuntimeException("Payment already exists for this order"
					);
			
		}
		
		// Step 3: create payment
		Payment payment = new Payment();
		
		payment.setOrder(order);
		
		// Amount comes from order, not from request
		
		payment.setAmount(order.getTotalAmount());
		
		payment.setPaymentMethod(request.getPaymentMethod());
		
		// for now, simulate successful payment
		
		payment.setStatus(PaymentStatus.SUCCESS);
		
		payment.setPaymentDate(LocalDateTime.now());
		
		// Step 4: save payment
		
		
		Payment savedPayment = paymentRepository.save(payment);
		
		order.setStatus(OrderStatus.CONFIRMED);
		orderRepository.save(order);
		
		// Convert Entity to response DTO
		return convertToResponse(savedPayment);
		
	}
	
	
	public PaymentResponse getPaymentByOrderId(int orderId) {

	    Payment payment = paymentRepository
	            .findByOrder_Id(orderId)
	            .orElseThrow(() ->
	                    new RuntimeException(
	                            "Payment not found for order id: " + orderId
	                    )
	            );

	    return convertToResponse(payment);
	}
	
	private PaymentResponse convertToResponse(Payment payment) {
		return new PaymentResponse(
				payment.getId(),
				payment.getOrder().getId()
				, payment.getAmount(),
				payment.getPaymentMethod(),
				payment.getStatus(),
				payment.getPaymentDate());
		
	}

	
	
	
}
