package com.govind.ecommerce.controller;

import com.govind.ecommerce.domain.USER_ROLE;
import com.govind.ecommerce.request.LoginOtpRequest;
import com.govind.ecommerce.request.LoginRequest;
import com.govind.ecommerce.response.ApiResponse;
import com.govind.ecommerce.response.AuthResponse;
import com.govind.ecommerce.response.SignupRequest;
import com.govind.ecommerce.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    // =========================================================
    // SIGNUP
    // =========================================================

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> createUserHandler(
            @RequestBody SignupRequest req) throws Exception {

        String jwt = authService.createUser(req);

        AuthResponse res = new AuthResponse();
        res.setJwt(jwt);
        res.setMessage("Register success");
        res.setRole(USER_ROLE.ROLE_CUSTOMER);

        return ResponseEntity.ok(res);
    }

    // =========================================================
    // SEND LOGIN OTP
    // =========================================================

    @PostMapping("/sent/login-signup-otp")
    public ResponseEntity<ApiResponse> sentOtpHandler(
            @RequestBody LoginOtpRequest req) {

        try {

            if (req.getEmail() == null ||
                    req.getEmail().trim().isEmpty()) {

                ApiResponse response = new ApiResponse();
                response.setMessage("Email is required");

                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(response);
            }

            authService.sentLoginOtp(
                    req.getEmail(),
                    req.getRole()
            );

            ApiResponse response = new ApiResponse();
            response.setMessage("OTP sent successfully");

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            e.printStackTrace();

            ApiResponse response = new ApiResponse();
            response.setMessage(
                    e.getMessage() != null
                            ? e.getMessage()
                            : "Failed to send OTP"
            );

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }
    }

    // =========================================================
    // LOGIN WITH OTP
    // =========================================================

    @PostMapping("/signin")
    public ResponseEntity<AuthResponse> loginHandler(
            @RequestBody LoginRequest req) {

        try {

            if (req.getEmail() == null ||
                    req.getEmail().trim().isEmpty()) {

                throw new Exception("Email is required");
            }

            if (req.getOtp() == null ||
                    req.getOtp().trim().isEmpty()) {

                throw new Exception("OTP is required");
            }

            AuthResponse authResponse =
                    authService.signing(req);

            return ResponseEntity.ok(authResponse);

        } catch (Exception e) {

            // VERY IMPORTANT:
            // This will show the actual backend error
            // instead of a generic 500.

            e.printStackTrace();

            AuthResponse response = new AuthResponse();

            response.setMessage(
                    e.getMessage() != null
                            ? e.getMessage()
                            : "Login failed"
            );

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }
    }
}