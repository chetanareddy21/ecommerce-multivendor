package com.govind.ecommerce.service;

import com.govind.ecommerce.model.User;
import com.govind.ecommerce.request.UpdateUserRequest;   // 👈 add this import

public interface UserService {
    public User findUserByJwtToken(String jwt);
    public User findUserByEmail(String email);
    public User updateUser(Long userId, UpdateUserRequest req) throws Exception;   // 👈 add this line
}