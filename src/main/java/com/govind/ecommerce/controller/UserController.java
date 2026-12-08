package com.govind.ecommerce.controller;


import com.govind.ecommerce.domain.USER_ROLE;
import com.govind.ecommerce.model.User;
import com.govind.ecommerce.repository.UserRepository;
import com.govind.ecommerce.response.AuthResponse;
import com.govind.ecommerce.response.SignupRequest;
import com.govind.ecommerce.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.govind.ecommerce.request.UpdateUserRequest;

@RestController
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    @GetMapping("/users/profile")
    public ResponseEntity<User> getUserProfile(
            @RequestHeader("Authorization") String jwt) {
        User user=userService.findUserByJwtToken(jwt);
        return ResponseEntity.ok(user);
    }
    @PutMapping("/users/profile")
    public ResponseEntity<User> updateUserProfile(
            @RequestHeader("Authorization") String jwt,
            @RequestBody UpdateUserRequest req) throws Exception {
        User user = userService.findUserByJwtToken(jwt);
        User updatedUser = userService.updateUser(user.getId(), req);
        return ResponseEntity.ok(updatedUser);
    }

}
