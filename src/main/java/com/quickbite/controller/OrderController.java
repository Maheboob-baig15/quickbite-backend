package com.quickbite.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.quickbite.dto.OrderDetailsResponse;
import com.quickbite.dto.OrderResponse;
import com.quickbite.dto.OrderTrackingResponse;
import com.quickbite.dto.UpdateOrderStatusRequest;
import com.quickbite.service.OrderService;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import com.quickbite.service.InvoiceService;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

	private final OrderService orderService;
	private final InvoiceService invoiceService;
	

	public OrderController(OrderService orderService,InvoiceService invoiceService) {
		this.orderService = orderService;
		this.invoiceService = invoiceService;
	}
	
	//PLACE ORDER
	
	@PostMapping("/{userId}/{addressId}")
	public ResponseEntity<OrderResponse> placeOrder(@PathVariable int userId, 
			@PathVariable int addressId,
			@RequestParam(required = false) String couponCode) {
		
		  System.out.println("PLACE ORDER CONTROLLER HIT");
		    System.out.println("User ID: " + userId);
		    System.out.println("Address ID: " + addressId);
		    
		    
		OrderResponse response = orderService.PlaceOrder(userId, addressId,couponCode);
		
		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(response);
		
	}
	
	@GetMapping("/user/{userId}")
	public ResponseEntity<List<OrderResponse>> getOrdersByUserId(
	        @PathVariable int userId) {

	    return ResponseEntity.ok(
	            orderService.getOrdersByUserId(userId)
	    );
	}
	
	@GetMapping("/{orderId}")
	public ResponseEntity<OrderDetailsResponse> getOrderById(@PathVariable int orderId) {
		OrderDetailsResponse response = orderService.getOrderById(orderId);
		
		return ResponseEntity.ok(response);
	}
	
	@PutMapping("/{orderId}/status")
	public ResponseEntity<OrderResponse> updateOrderStatus(@PathVariable int orderId, @RequestBody UpdateOrderStatusRequest request) {
		
		OrderResponse response =
				orderService.updateOrderStatus(
						orderId, 
						request.getStatus()
						);
		return ResponseEntity.ok(response);
	}
	
	@PutMapping("/{orderId}/cancel")
	public ResponseEntity<OrderResponse> cancelOrder(@PathVariable int orderId) {
		OrderResponse response = orderService.cancelOrder(orderId);
		
		return ResponseEntity.ok(response);
	}
	
	@GetMapping("/{orderId}/tracking")
	public ResponseEntity<OrderTrackingResponse> trackOrder(@PathVariable int orderId) {
		OrderTrackingResponse response = orderService.trackOrder(orderId);
		
		return ResponseEntity.ok(response);
	}
	
	@GetMapping
	public ResponseEntity<?> getAllOrders() {
	    return ResponseEntity.ok(orderService.getAllOrders());
	}
	
	@PutMapping("/{orderId}/location")
    public ResponseEntity<?> updateOrderLocation(
            @PathVariable int orderId,
            @RequestBody Map<String, Double> payload) {
        return ResponseEntity.ok(
                orderService.updateOrderLocation(orderId, payload.get("lat"), payload.get("lng"))
        );
    }

    @GetMapping("/{orderId}/location")
    public ResponseEntity<?> getOrderLocation(@PathVariable int orderId) {
        return ResponseEntity.ok(orderService.getOrderLocation(orderId));
    }
	
    @GetMapping("/{orderId}/invoice")
    public ResponseEntity<byte[]> downloadInvoice(@PathVariable int orderId) {
        byte[] pdfBytes = invoiceService.generateInvoicePdf(orderId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=QuickBite-Invoice-QB-" + orderId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
	
}
