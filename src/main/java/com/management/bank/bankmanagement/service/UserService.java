package com.management.bank.bankmanagement.service;

import com.management.bank.bankmanagement.dto.UserRequest;
import com.management.bank.bankmanagement.dto.UserResponse;

import java.util.List;

public interface UserService {
    UserResponse createUser(UserRequest request);
    UserResponse getUserById(Long id);
    UserResponse getUserByUsername(String username);
    List<UserResponse> getAllUsers();
    UserResponse updateUser(Long id, UserRequest request);
    void deleteUser(Long id);

}
