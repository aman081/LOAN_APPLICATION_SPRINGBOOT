package com.groww.loan_application.user.service;

import com.groww.loan_application.user.dto.CreateUserRequest;
import com.groww.loan_application.user.dto.UserResponse;
import com.groww.loan_application.user.entity.User;
import com.groww.loan_application.common.exception.DuplicateResourceException;
import com.groww.loan_application.common.exception.ResourceNotFoundException;
import com.groww.loan_application.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class UserService {

    private final UserRepository userRepository;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("User with email " + request.email() + " already exists");
        }

        User user = mapToEntity(request);

        User savedUser = userRepository.save(user);
        return mapToUserResponse(savedUser);
    }


    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return mapToUserResponse(user);
    }

    private UserResponse mapToUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getMonthlyIncome(),
                user.getCreditScore()
        );
    }

    private User mapToEntity(CreateUserRequest request) {
        return new User(
                request.name(),
                request.email(),
                request.monthlyIncome(),
                request.creditScore()
        );
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToUserResponse)
                .toList();
    }

    public UserResponse updateUser(Long id, CreateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        if (!user.getEmail().equals(request.email()) && userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("User with email " + request.email() + " already exists");
        }

        user.setName(request.name());
        user.setEmail(request.email());
        user.setMonthlyIncome(request.monthlyIncome());
        user.setCreditScore(request.creditScore());

        User updatedUser = userRepository.save(user);
        return mapToUserResponse(updatedUser);
    }

    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }
}