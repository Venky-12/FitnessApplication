package com.fitness.userService.service;

import com.fitness.userService.dto.RegisterRequest;
import com.fitness.userService.dto.UserResponse;
import com.fitness.userService.model.User;
import com.fitness.userService.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UserService {

    private UserRepository userRepository;


    public  UserResponse getUserProfile(String userId) {
        User user = userRepository.findById(userId).orElseThrow(()->new RuntimeException("User not found"));

        UserResponse response = new UserResponse();
        response.setEmail(user.getEmail());
        response.setPassword(user.getPassword());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setCreatedAt(user.getCreatedAt());
        response.setUpdatedAt(user.getUpdatedAt());

        return response;

    }

    public  UserResponse register(@Valid RegisterRequest registerRequest) {
        if(userRepository.existsByEmail(registerRequest.getEmail())){
            User exisitingUser = userRepository.findByEmail(registerRequest.getEmail());
            UserResponse response = new UserResponse();
            response.setEmail(exisitingUser.getEmail());
            response.setKeycloakId(exisitingUser.getKeycloakId());
            response.setPassword(exisitingUser.getPassword());
            response.setFirstName(exisitingUser.getFirstName());
            response.setLastName(exisitingUser.getLastName());
            response.setCreatedAt(exisitingUser.getCreatedAt());
            response.setUpdatedAt(exisitingUser.getUpdatedAt());
            return response;
        }
        User user = new User();
        user.setEmail(registerRequest.getEmail());
        user.setKeycloakId(registerRequest.getKeycloakId());
        user.setPassword(registerRequest.getPassword());
        user.setFirstName(registerRequest.getFirstName());
        user.setLastName(registerRequest.getLastName());
        User savedUser = userRepository.save(user);

        UserResponse response = new UserResponse();
        response.setEmail(savedUser.getEmail());
        response.setPassword(savedUser.getPassword());
        response.setKeycloakId(savedUser.getKeycloakId());
        response.setFirstName(savedUser.getFirstName());
        response.setLastName(savedUser.getLastName());
        response.setCreatedAt(savedUser.getCreatedAt());
        response.setUpdatedAt(savedUser.getUpdatedAt());

        return response;


    }

    public Boolean existsByUserId(String userId) {
        return userRepository.existsById(userId);
    }

    public Boolean existsByKeycloakId(String keycloakId) {
        return userRepository.existsByKeycloakId(keycloakId);
    }
}
