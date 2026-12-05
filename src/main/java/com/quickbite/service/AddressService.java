package com.quickbite.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.quickbite.dto.AddressRequest;
import com.quickbite.dto.AddressResponse;
import com.quickbite.entity.Address;
import com.quickbite.entity.User;
import com.quickbite.repository.AddressRepository;
import com.quickbite.repository.UserRepository;

@Service
public class AddressService {

	private final AddressRepository addressRepository;
	private final UserRepository userRepository;
	public AddressService(AddressRepository addressRepository, UserRepository userRepository) {
		this.addressRepository = addressRepository;
		this.userRepository = userRepository;
	}
	
	public AddressResponse addAddress(AddressRequest request) {
		
		// STEP 1: Find the user
		
		User user = userRepository
				.findById(request.getUserId())
				.orElseThrow(() -> new RuntimeException(""
						+ "user not found with id: " + request.getUserId()
						)
					);
		// STEP 2: Create address entity
		
		Address address=new Address();
		
		address.setAddressLine(request.getAddressLine());
		address.setCity(request.getCity());
		address.setState(request.getState());
		address.setPincode(request.getPincode());
		address.setType(request.getType() != null ? request.getType() : "HOME");
		address.setName(request.getName());
		address.setMobile(request.getMobile());
		address.setLandmark(request.getLandmark());
		address.setDefault(request.isDefault());
		// Connect address with user
		address.setUser(user);
		
		// STEP 3: save address
		
		Address savedAddress = addressRepository.save(address);
		
		// STEP 4: COnvert entity to response
		
		return convertToResponse(savedAddress);
		
		
	}
	
	public List<AddressResponse> getAddressesByUserId(int userId) {
		// STEP 1: check whether the user exist
		
		userRepository.findById(userId)
		.orElseThrow(() -> new RuntimeException(
				"User not found with id: " + userId)
				);
		// STEP 2: Get all addreses belonging to the user
		List<Address> addresses = 
				addressRepository.findByUser_id(userId);
		
		// STEP 3: Convert address entities to AddressResponse
		return addresses.stream()
				.map(this::convertToResponse)
				.toList();
		
	}
	
	public AddressResponse updateAddress(
			int addressId, 
			AddressRequest request) {
		
		// STEP 1: Find the address
		
		Address address = addressRepository
				.findById(addressId)
				.orElseThrow(() -> new RuntimeException(
						"Address not found with id: " + addressId)
						);
		// STEP 2: Find and validate the user
		User user = userRepository
				.findById(request.getUserId())
				.orElseThrow( () -> new RuntimeException(
						"User not found with id: "+ request.getUserId()
						)
				);
	
		//STEP 3: update address details 
		
		address.setAddressLine(request.getAddressLine());
		address.setCity(request.getCity());
		address.setState(request.getState());
		address.setPincode(request.getPincode());
		address.setType(request.getType() != null ? request.getType() : "HOME");
		address.setName(request.getName());
		address.setMobile(request.getMobile());
		address.setLandmark(request.getLandmark());
		address.setDefault(request.isDefault());
		
		// Keep/Update the user relationship
		address.setUser(user);
		
		// STEP 4: Save updated address
		Address updatedAddress = addressRepository.save(address);
		
		// STEP 5: Return response
		return convertToResponse(updatedAddress);
		
	}
	
	public void deleteAddress(int addressId) {
		// STEP 1: find the address
		Address address = addressRepository
				.findById(addressId)
				.orElseThrow(() -> new RuntimeException(
						"Address in not found with id: " + addressId)
						);
		
		// STEP 2: Delete the address
		addressRepository.delete(address);
		
	}
	
	private AddressResponse convertToResponse(Address address) {
	    return new AddressResponse(
	            address.getId(),
	            address.getUser().getId(),
	            address.getType(),
	            address.getName(),
	            address.getMobile(),
	            address.getAddressLine(),
	            address.getCity(),
	            address.getState(),
	            address.getPincode(),
	            address.getLandmark(),
	            address.isDefault()
	    );
	}
	
}
