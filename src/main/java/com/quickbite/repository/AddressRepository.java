package com.quickbite.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.quickbite.entity.Address;

public interface AddressRepository extends JpaRepository<Address, Integer>{

	List<Address> findByUser_id(int userId);
	
}
