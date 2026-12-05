package com.quickbite.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.quickbite.entity.Order;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends 
       JpaRepository<Order, Integer>{
	
	List<Order> findByUser_Id(int userId);
	
	List<Order> findByUser_IdOrderByOrderDateDesc(int userId);
	
	List<Order> findAllByOrderByOrderDateDesc();
	
	@Query("SELECT DISTINCT oi.order FROM OrderItem oi " +
		       "WHERE oi.food.restaurant.owner.id = :ownerId " +
		       "ORDER BY oi.order.orderDate DESC")
		List<Order> findOrdersByRestaurantOwnerId(@Param("ownerId") int ownerId);

}
