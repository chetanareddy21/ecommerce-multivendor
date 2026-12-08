package com.govind.ecommerce.service.impl;

import com.govind.ecommerce.config.JwtProvider;
import com.govind.ecommerce.model.User;
import com.govind.ecommerce.repository.UserRepository;
import com.govind.ecommerce.request.UpdateUserRequest;
import com.govind.ecommerce.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final JwtProvider jwtProvider;

    @Override
    public User findUserByJwtToken(String jwt) {
        String email = jwtProvider.getEmailFromJwtToken(jwt);
        return this.findUserByEmail(email);
    }

    @Override
    public User findUserByEmail(String email) {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new RuntimeException("user not found with email-" + email);
        }
        return user;
    }

    @Override
    public User updateUser(Long userId, UpdateUserRequest req) throws Exception {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new Exception("user not found with id-" + userId));

        if (req.getFullName() != null && !req.getFullName().isBlank()) {
            user.setFullName(req.getFullName());
        }
        if (req.getMobile() != null && !req.getMobile().isBlank()) {
            user.setMobile(req.getMobile());
        }

        return userRepository.save(user);
    }
}