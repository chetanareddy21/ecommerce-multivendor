package com.govind.ecommerce.service;

import com.govind.ecommerce.domain.USER_ROLE;
import com.govind.ecommerce.request.LoginRequest;
import com.govind.ecommerce.response.AuthResponse;
import com.govind.ecommerce.response.SignupRequest;

public interface AuthService {

    void sentLoginOtp(String email, USER_ROLE role) throws Exception;

    String createUser(SignupRequest req) throws Exception;

    AuthResponse signing(LoginRequest req) throws Exception;
}