package com.quickbite.service;

import java.util.List;
import java.util.Map;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.quickbite.dto.UserRequest;
import com.quickbite.dto.UserResponse;
import com.quickbite.entity.User;
import com.quickbite.exception.UserNotFoundException;
import com.quickbite.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final OtpService otpService;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       OtpService otpService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
		this.otpService = otpService;
    }

    // CREATE USER
    public UserResponse createUser(UserRequest request) {

    	if (userRepository.existsByEmail(request.getEmail())) {
    	    throw new RuntimeException("Email is already registered: " + request.getEmail());
    	}
    	
    	
        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setPhone(request.getPhone());
        String hashedPassword =
                passwordEncoder.encode(request.getPassword());

        user.setPassword(hashedPassword);
        
        String requestedRole = request.getRole();
        if ("RESTAURANT_OWNER".equalsIgnoreCase(requestedRole)) {
            user.setRole("RESTAURANT_OWNER");
        } else {
            user.setRole("CUSTOMER");
        }

        user.setVerified(false);
        
        User savedUser = userRepository.save(user);
        
        otpService.sendOtp(savedUser.getEmail(), "SIGNUP");

        return convertToResponse(savedUser);
    }

    // GET ALL USERS
    public List<UserResponse> getAllUsers() {

        List<User> users = userRepository.findAll();

        return users.stream()
                .map(user -> convertToResponse(user))
                .toList();
    }

    // GET USER BY ID
    public UserResponse getUserById(int id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "User not found with id: " + id
                        )
                );

        return convertToResponse(user);
    }

    // DELETE USER
    public void deleteUser(int id) {

        if (!userRepository.existsById(id)) {

            throw new UserNotFoundException(
                    "User not found with id: " + id
            );
        }

        userRepository.deleteById(id);
    }
    
    public Map<String, Object> updateMyProfile(String name, String phone) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Logged-in user not found"));

        if (name != null && !name.isBlank()) {
            user.setName(name.trim());
        }
        if (phone != null && !phone.isBlank()) {
            if (!phone.trim().matches("\\d{10}")) {
                throw new RuntimeException("Phone number must be exactly 10 digits.");
            }
            user.setPhone(phone.trim());
        }

        User saved = userRepository.save(user);
        return Map.of(
                "userId", saved.getId(),
                "name", saved.getName(),
                "email", saved.getEmail(),
                "phone", saved.getPhone() != null ? saved.getPhone() : "",
                "role", saved.getRole()
        );
    }

    // ENTITY → RESPONSE DTO
    private UserResponse convertToResponse(User user) {

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole()
        );
    }
}