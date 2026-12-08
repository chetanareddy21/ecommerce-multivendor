package com.govind.ecommerce.service.impl;

import com.govind.ecommerce.config.JwtProvider;
import com.govind.ecommerce.domain.USER_ROLE;
import com.govind.ecommerce.model.Cart;
import com.govind.ecommerce.model.Seller;
import com.govind.ecommerce.model.User;
import com.govind.ecommerce.model.VerificationCode;
import com.govind.ecommerce.repository.CartRepository;
import com.govind.ecommerce.repository.SellerRepository;
import com.govind.ecommerce.repository.UserRepository;
import com.govind.ecommerce.repository.VerificationCodeRepository;
import com.govind.ecommerce.request.LoginRequest;
import com.govind.ecommerce.response.AuthResponse;
import com.govind.ecommerce.response.SignupRequest;
import com.govind.ecommerce.service.AuthService;
import com.govind.ecommerce.service.EmailService;
import com.govind.ecommerce.utils.OtpUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final VerificationCodeRepository verificationCodeRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CartRepository cartRepository;
    private final JwtProvider jwtProvider;
    private final EmailService emailService;
    private final CustomUserServiceImpl customUserServiceImpl;
    private final SellerRepository sellerRepository;

    // =========================================================
    // SEND LOGIN / SIGNUP OTP
    // =========================================================

    @Override
    public void sentLoginOtp(
            String email,
            USER_ROLE role
    ) throws Exception {

        if (email == null || email.trim().isEmpty()) {
            throw new Exception("Email is required");
        }

        email = email.trim().toLowerCase();

        String SIGNING_PREFIX = "signing_";

        /*
         * Customer frontend sends:
         *
         * signing_maggidimanogna@gmail.com
         *
         * Seller frontend can also send:
         *
         * signing_manognamaggidi@gmail.com
         *
         * Remove the prefix before checking the database.
         */
        if (email.startsWith(SIGNING_PREFIX)) {

            email = email.substring(
                    SIGNING_PREFIX.length()
            );

            /*
             * SELLER
             */
            if (role == USER_ROLE.ROLE_SELLER) {

                Seller seller =
                        sellerRepository.findByEmail(email);

                if (seller == null) {
                    throw new Exception(
                            "Seller does not exist with provided email"
                    );
                }
            }

            /*
             * CUSTOMER
             */
            else {

                User user =
                        userRepository.findByEmail(email);

                if (user == null) {
                    throw new Exception(
                            "User does not exist with provided email"
                    );
                }
            }
        }

        /*
         * Check whether an old OTP already exists.
         */
        VerificationCode existingCode =
                verificationCodeRepository.findByEmail(email);

        if (existingCode != null) {
            verificationCodeRepository.delete(
                    existingCode
            );
        }

        /*
         * Generate new OTP.
         */
        String otp =
                OtpUtil.generateOtp();

        VerificationCode verificationCode =
                new VerificationCode();

        verificationCode.setOtp(otp);
        verificationCode.setEmail(email);

        verificationCodeRepository.save(
                verificationCode
        );

        /*
         * Send OTP email.
         */
        String subject =
                "Govind Store Login/Signup OTP";

        String text =
                "Your Govind Store login/signup OTP is: "
                        + otp;

        emailService.sendVerificationOtpEmail(
                email,
                otp,
                subject,
                text
        );
    }

    // =========================================================
    // CREATE CUSTOMER
    // =========================================================

    @Override
    public String createUser(
            SignupRequest req
    ) throws Exception {

        if (req.getEmail() == null ||
                req.getEmail().trim().isEmpty()) {

            throw new Exception(
                    "Email is required"
            );
        }

        if (req.getOtp() == null ||
                req.getOtp().trim().isEmpty()) {

            throw new Exception(
                    "OTP is required"
            );
        }

        String email =
                req.getEmail()
                        .trim()
                        .toLowerCase();

        /*
         * Find OTP.
         */
        VerificationCode verificationCode =
                verificationCodeRepository
                        .findByEmail(email);

        if (verificationCode == null) {

            throw new Exception(
                    "OTP not found. Please request a new OTP"
            );
        }

        /*
         * Verify OTP.
         */
        if (!verificationCode
                .getOtp()
                .equals(req.getOtp())) {

            throw new Exception(
                    "Wrong OTP"
            );
        }

        /*
         * Check whether customer already exists.
         */
        User user =
                userRepository.findByEmail(email);

        /*
         * Create customer if necessary.
         */
        if (user == null) {

            User createdUser =
                    new User();

            createdUser.setEmail(email);

            createdUser.setFullName(
                    req.getFullName()
            );

            createdUser.setRole(
                    USER_ROLE.ROLE_CUSTOMER
            );

            /*
             * Your current code uses
             * this default mobile number.
             */
            createdUser.setMobile(
                    "9876543210"
            );

            /*
             * Encode OTP as password.
             */
            createdUser.setPassword(
                    passwordEncoder.encode(
                            req.getOtp()
                    )
            );

            user =
                    userRepository.save(
                            createdUser
                    );

            /*
             * Create cart for customer.
             */
            Cart cart =
                    new Cart();

            cart.setUser(user);

            cartRepository.save(cart);
        }

        /*
         * Create customer authority.
         */
        List<GrantedAuthority> authorities =
                new ArrayList<>();

        authorities.add(
                new SimpleGrantedAuthority(
                        USER_ROLE.ROLE_CUSTOMER.toString()
                )
        );

        /*
         * Create authentication.
         */
        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        email,
                        null,
                        authorities
                );

        SecurityContextHolder
                .getContext()
                .setAuthentication(
                        authentication
                );

        /*
         * Generate JWT.
         */
        return jwtProvider.generateToken(
                authentication
        );
    }

    // =========================================================
    // LOGIN
    // =========================================================

    @Override
    public AuthResponse signing(
            LoginRequest req
    ) throws Exception {

        String username =
                req.getEmail();

        String otp =
                req.getOtp();

        if (username == null ||
                username.trim().isEmpty()) {

            throw new Exception(
                    "Email is required"
            );
        }

        if (otp == null ||
                otp.trim().isEmpty()) {

            throw new Exception(
                    "OTP is required"
            );
        }

        username =
                username
                        .trim()
                        .toLowerCase();

        otp =
                otp.trim();

        /*
         * Authenticate user/seller.
         */
        Authentication authentication =
                authenticate(
                        username,
                        otp
                );

        SecurityContextHolder
                .getContext()
                .setAuthentication(
                        authentication
                );

        /*
         * Generate JWT.
         */
        String token =
                jwtProvider.generateToken(
                        authentication
                );

        AuthResponse authResponse =
                new AuthResponse();

        authResponse.setJwt(token);

        authResponse.setMessage(
                "Login success"
        );

        /*
         * Get role from authentication.
         */
        Collection<? extends GrantedAuthority>
                authorities =
                authentication.getAuthorities();

        String roleName =
                authorities.isEmpty()
                        ? null
                        : authorities
                        .iterator()
                        .next()
                        .getAuthority();

        if (roleName != null) {

            authResponse.setRole(
                    USER_ROLE.valueOf(
                            roleName
                    )
            );
        }

        return authResponse;
    }

    // =========================================================
    // AUTHENTICATE USER / SELLER
    // =========================================================

    private Authentication authenticate(
            String username,
            String otp
    ) throws Exception {

        String email = username;

        /*
         * Remove signing_ prefix if present.
         *
         * Example:
         *
         * signing_maggidimanogna@gmail.com
         *
         * becomes:
         *
         * maggidimanogna@gmail.com
         */
        if (email.startsWith("signing_")) {

            email =
                    email.substring(
                            "signing_".length()
                    );
        }

        /*
         * Remove seller_ prefix if it is ever
         * sent by the frontend.
         *
         * Example:
         *
         * seller_manognamaggidi@gmail.com
         *
         * becomes:
         *
         * manognamaggidi@gmail.com
         */
        if (email.startsWith("seller_")) {

            email =
                    email.substring(
                            "seller_".length()
                    );
        }

        email =
                email.trim()
                        .toLowerCase();

        /*
         * Find user/seller.
         *
         * CustomUserServiceImpl will:
         *
         * 1. Check USER table
         * 2. If not found, check SELLER table
         */
        UserDetails userDetails;

        try {

            userDetails =
                    customUserServiceImpl
                            .loadUserByUsername(
                                    email
                            );

        } catch (
                UsernameNotFoundException e
        ) {

            throw new BadCredentialsException(
                    "User or seller does not exist with provided email"
            );
        }

        if (userDetails == null) {

            throw new BadCredentialsException(
                    "User or seller does not exist with provided email"
            );
        }

        /*
         * Find OTP.
         */
        VerificationCode verificationCode =
                verificationCodeRepository
                        .findByEmail(email);

        /*
         * OTP doesn't exist.
         */
        if (verificationCode == null) {

            throw new Exception(
                    "OTP not found. Please request a new OTP"
            );
        }

        /*
         * Verify OTP.
         */
        if (!verificationCode
                .getOtp()
                .equals(otp)) {

            throw new Exception(
                    "Wrong OTP"
            );
        }

        /*
         * Authentication successful.
         */
        return new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
        );
    }
}