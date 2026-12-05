package com.quickbite.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.quickbite.dto.OrderDetailsResponse;
import com.quickbite.dto.OrderItemResponse;
import com.quickbite.dto.OrderResponse;
import com.quickbite.dto.OrderTrackingResponse;
import com.quickbite.entity.CartItem;
import com.quickbite.entity.Order;
import com.quickbite.entity.OrderItem;
import com.quickbite.entity.OrderStatus;
import com.quickbite.entity.Payment;
import com.quickbite.entity.User;
import com.quickbite.entity.Address;
import com.quickbite.enums.PaymentStatus;
import com.quickbite.repository.AddressRepository;
import com.quickbite.repository.CartItemRepository;
import com.quickbite.repository.OrderItemRepository;
import com.quickbite.repository.OrderRepository;
import com.quickbite.repository.PaymentRepository;
import com.quickbite.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;

import jakarta.transaction.Transactional;

@Service
public class OrderService {

	private final OrderRepository orderRepository;
	private final OrderItemRepository orderItemRepository;
	private final CartItemRepository cartItemRepository;
	private final UserRepository userRepository;
	private final PaymentRepository paymentRepository;
	private final AddressRepository addressRepository;
	
	public OrderService(
			OrderRepository orderRepository, 
			OrderItemRepository orderItemRepository,
			CartItemRepository cartItemRepository, 
			UserRepository userRepository, 
			PaymentRepository paymentRepository,
			AddressRepository addressRepository) {
		
		this.orderRepository = orderRepository;
		this.orderItemRepository = orderItemRepository;
		this.cartItemRepository = cartItemRepository;
		this.userRepository = userRepository;
		this.paymentRepository = paymentRepository;
		this.addressRepository = addressRepository;
		}
	
	@Transactional
	public OrderResponse PlaceOrder(
	        int userId,
	        int addressId) {

	    // STEP 1: Find the user
	    User user = userRepository
	            .findById(userId)
	            .orElseThrow(() ->
	                    new RuntimeException(
	                            "User not found with id: " + userId
	                    )
	            );

	    // STEP 2: Find the selected address
	    Address address = addressRepository
	            .findById(addressId)
	            .orElseThrow(() ->
	                    new RuntimeException(
	                            "Address not found with id: " + addressId
	                    )
	            );

	    // STEP 3: Verify address belongs to this user
	    if (address.getUser().getId() != userId) {
	        throw new RuntimeException(
	                "This address does not belong to the user"
	        );
	    }

	    // STEP 4: Get all cart items
	    List<CartItem> cartItems =
	            cartItemRepository.findByUser_Id(userId);

	    // Prevent placing an empty order
	    if (cartItems.isEmpty()) {
	        throw new RuntimeException(
	                "Cart is empty. Cannot place order"
	        );
	    }

	    // STEP 5: Calculate total amount
	    double totalAmount = cartItems.stream()
	            .mapToDouble(cartItem ->
	                    cartItem.getFood().getPrice()
	                            * cartItem.getQuantity()
	            )
	            .sum();

	    // STEP 6: Create order
	    Order order = new Order();

	    order.setUser(user);
	    order.setAddress(address); // Selected delivery address
	    order.setTotalAmount(totalAmount);
	    order.setOrderDate(LocalDateTime.now());
	    order.setStatus(OrderStatus.PLACED);

	    // Save order first to generate order ID
	    Order savedOrder = orderRepository.save(order);

	    // STEP 7: Convert CartItems into OrderItems
	    for (CartItem cartItem : cartItems) {

	        OrderItem orderItem = new OrderItem();

	        orderItem.setOrder(savedOrder);
	        orderItem.setFood(cartItem.getFood());
	        orderItem.setQuantity(cartItem.getQuantity());

	        // Save food price at the time of ordering
	        orderItem.setPrice(
	                cartItem.getFood().getPrice()
	        );

	        orderItemRepository.save(orderItem);
	    }

	    // STEP 8: Clear cart after successful order
	    cartItemRepository.deleteByUser_Id(userId);

	    // STEP 9: Return response
	    return convertToResponse(savedOrder);
	}
	
	
	public List<OrderResponse> getAllOrders() {
	    String email = SecurityContextHolder.getContext().getAuthentication().getName();
	    User currentUser = userRepository.findByEmail(email)
	            .orElseThrow(() -> new RuntimeException("Logged-in user not found"));

	    List<Order> orders;
	    if ("ADMIN".equalsIgnoreCase(currentUser.getRole())) {
	        orders = orderRepository.findAllByOrderByOrderDateDesc();
	    } else {
	        orders = orderRepository.findOrdersByRestaurantOwnerId(currentUser.getId());
	    }

	    return orders.stream()
	            .map(this::convertToResponse)
	            .toList();
	}
	
	
	public List<OrderResponse> getOrdersByUserId(int userId) {

	    // Check whether user exists
	    userRepository.findById(userId)
	            .orElseThrow(() ->
	                    new RuntimeException(
	                            "User not found with id: " + userId
	                    )
	            );

	    List<Order> orders =
	            orderRepository.findByUser_IdOrderByOrderDateDesc(userId);

	    return orders.stream()
	            .map(this::convertToResponse)
	            .toList();
	}
	
	
	public OrderDetailsResponse getOrderById(int orderId) {

	    // STEP 1: Find the order
	    Order order = orderRepository.findById(orderId)
	            .orElseThrow(() ->
	                    new RuntimeException(
	                            "Order not found with id: " + orderId
	                    )
	            );

	    // STEP 2: Get all items belonging to this order
	    List<OrderItem> orderItems =
	            orderItemRepository.findByOrder_Id(orderId);

	    // STEP 3: Convert OrderItems into OrderItemResponse
	    List<OrderItemResponse> items = orderItems.stream()
	            .map(orderItem -> {

	                double totalPrice =
	                        orderItem.getPrice()
	                                * orderItem.getQuantity();

	                return new OrderItemResponse(
	                        orderItem.getFood().getId(),
	                        orderItem.getFood().getName(),
	                        orderItem.getPrice(),
	                        orderItem.getQuantity(),
	                        totalPrice
	                );
	            })
	            .toList();

	    // STEP 4: Return complete order details
	    return new OrderDetailsResponse(
	            order.getId(),
	            order.getUser().getId(),
	            order.getTotalAmount(),
	            order.getOrderDate(),
	            order.getStatus(),
	            items
	    );
	}
	 
	public OrderResponse updateOrderStatus(
	        int orderId,
	        OrderStatus status) {

	    // STEP 1: Find the order
	    Order order = orderRepository.findById(orderId)
	            .orElseThrow(() ->
	                    new RuntimeException(
	                            "Order not found with id: " + orderId
	                    )
	            );
	    
	    
	    String email = SecurityContextHolder.getContext().getAuthentication().getName();
	    User currentUser = userRepository.findByEmail(email)
	            .orElseThrow(() -> new RuntimeException("Logged-in user not found"));

	    if (!"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
	        boolean ownsOrder = orderRepository
	                .findOrdersByRestaurantOwnerId(currentUser.getId())
	                .stream()
	                .anyMatch(o -> o.getId() == orderId);
	        if (!ownsOrder) {
	            throw new RuntimeException("Access denied: this order does not belong to your restaurant.");
	        }
	    }
	    
	    OrderStatus currentStatus = order.getStatus();

	    // STEP 2: Prevent updating cancelled orders
	    if (currentStatus == OrderStatus.CANCELLED) {
	        throw new RuntimeException(
	                "Cancelled order status cannot be updated"
	        );
	    }

	    // STEP 3: Prevent updating delivered orders
	    if (currentStatus == OrderStatus.DELIVERED) {

	    	     throw new RuntimeException(
	    	    		 "Delivered order status cannot be updated");
	       
	        }
	    
	    // STep :4 Validate allowed status transition
	    
	        boolean validTransition =false;
	        
	        switch (currentStatus) {
	        
	        case PLACED:
	        	if(status == OrderStatus.CONFIRMED
	        	|| status == OrderStatus.CANCELLED) {
	        		validTransition =true;
	        	}
	        	
	        	break;
	        	
	        case CONFIRMED:
	        	if(status == OrderStatus.PREPARING ||
	        	   status == OrderStatus.CANCELLED) {
	        		
	        		validTransition =true;
	        	}
	        	
	        	
	        	break;
	        	
	        case PREPARING:
	      
	        	
	        	if(status == OrderStatus.OUT_FOR_DELIVERY ||
	        	   status == OrderStatus.CANCELLED) {
	        		validTransition =true;
	        	}
	        	
	        	break;
	        	
	        case OUT_FOR_DELIVERY:
	        	if(status == OrderStatus.DELIVERED) {
	        		validTransition = true;
	        	}
	        
	        	break;
	        	
	        	default:
	        		validTransition = false;
	        
	        }

	        if(!validTransition) {
	        	throw new RuntimeException(
	        			"Invalid order status transition from"
	        			+ currentStatus
	        			+ " to "
	        			+ status);
	        }
	        
	        // STEP 5: check successful payment before confirmation
	        if(status == OrderStatus.CONFIRMED) {
	        	
	        	Payment payment = paymentRepository.findByOrder_Id(orderId)
	        	.orElseThrow(() -> new RuntimeException(
	        			"Payment not found for this order")
	        			);
	        	if(payment.getStatus() != PaymentStatus.SUCCESS) {
	        		throw new RuntimeException(
	        				"Order cannot be confirmed because payment is not successful"
	        				);
	        	}
	     }
	     
	        // STEP 6: Update order status
	        order.setStatus(status);
	        
	        // STEP 7: Save update order
	        Order updatedOrder = orderRepository.save(order);
	    
	        // STEP 8: Return response
	        return convertToResponse(updatedOrder);


	}
	
	public OrderResponse cancelOrder(int orderId) {
		Order order = orderRepository
				.findById(orderId)
				.orElseThrow(() -> new RuntimeException(
						"Order not found with id: " + orderId)
						);
		// Step 2: check whether order is already cancelled 
		
		if(order.getStatus()==OrderStatus.CANCELLED) {
			throw new RuntimeException("Order is already cancelled");
			
		}
		
		//Step:3 prevent cancellation after delivery 
		if(order.getStatus()==OrderStatus.DELIVERED) {
			throw new RuntimeException("Delivered order cannot be cancelled");
		}
		
		// step:4 prevent cancellation when out for delivery
		if(order.getStatus()==OrderStatus.OUT_FOR_DELIVERY) {
			throw new RuntimeException(
					"Order cannot be cancelled because it is out for delivery");
		}
		
		// Step:5 cancel the order
		order.setStatus(OrderStatus.CANCELLED);
		
		Order updatedOrder = orderRepository.save(order);
		
		
		// Step:6 Return updated response
		return convertToResponse(updatedOrder);
	}
	
	public List<OrderResponse> getOrderByUserId(int userId) {
		
		User user = userRepository
				.findById(userId)
				.orElseThrow(() -> new RuntimeException(
						"User not found with id: "+ userId)
						);
		List<Order> orders = 
				orderRepository.findByUser_IdOrderByOrderDateDesc(
						user.getId()
						);
		return orders.stream()
				.map(this::convertToResponse)
				.toList();
	}
	
	public OrderTrackingResponse trackOrder(int orderId) {
		// STEP 1: Fond the order
		
		Order order=orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("order not found with id: " + orderId)
				);
		
		// STEP 2: Return tracking information
		return new OrderTrackingResponse(
				order.getId(),
				order.getStatus(),
				order.getOrderDate()
				);
				
	}
	
	
	private OrderResponse convertToResponse(Order order) {
		return new OrderResponse(
				order.getId(),
                order.getUser().getId(),
                order.getTotalAmount(),
                order.getOrderDate(),
                order.getStatus()
				);
	}
	
	public Map<String, Object> updateOrderLocation(int orderId, Double lat, Double lng) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));

        if (lat == null || lng == null) {
            throw new RuntimeException("Latitude and longitude are required.");
        }

        order.setRiderLat(lat);
        order.setRiderLng(lng);
        orderRepository.save(order);

        Map<String, Object> result = new HashMap<>();
        result.put("orderId", order.getId());
        result.put("status", order.getStatus().name());
        result.put("riderLat", order.getRiderLat());
        result.put("riderLng", order.getRiderLng());
        return result;
    }

    public Map<String, Object> getOrderLocation(int orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));

        Map<String, Object> result = new HashMap<>();
        result.put("orderId", order.getId());
        result.put("status", order.getStatus().name());
        result.put("riderLat", order.getRiderLat());
        result.put("riderLng", order.getRiderLng());
        return result;
    }
	
	
}
