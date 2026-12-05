package com.quickbite.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.quickbite.dto.AddressRequest;
import com.quickbite.dto.AddressResponse;
import com.quickbite.service.AddressService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {

	private final AddressService addressService;

	public AddressController(AddressService addressService) {
		super();
		this.addressService = addressService;
	}
	
	@PostMapping
	public ResponseEntity<AddressResponse> addAddress( @Valid @RequestBody AddressRequest request) {
		
		AddressResponse response = addressService.addAddress(request);
		
		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(response);
		
	}
	
	@GetMapping("/user/{userId}")
	public ResponseEntity<List<AddressResponse>> getAddressesByUserId(
	        @PathVariable int userId) {

	    return ResponseEntity.ok(
	            addressService.getAddressesByUserId(userId)
	    );
	}
	
	@PutMapping("/{addressId}")
	public ResponseEntity<AddressResponse> updatedAddress(
			@PathVariable int addressId, @Valid @RequestBody AddressRequest request){
		
		AddressResponse response = addressService.updateAddress(addressId, request);
		
		return ResponseEntity.ok(response);
	}
	
	@DeleteMapping("/{addressId}")
	public ResponseEntity<Void> deleteAddress(@PathVariable int addressId){
		addressService.deleteAddress(addressId);
		
		return ResponseEntity.noContent().build();
	}
	
}
