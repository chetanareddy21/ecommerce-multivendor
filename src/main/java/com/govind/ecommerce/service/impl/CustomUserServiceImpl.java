package com.govind.ecommerce.service.impl;

import com.govind.ecommerce.domain.USER_ROLE;
import com.govind.ecommerce.model.Seller;
import com.govind.ecommerce.model.User;
import com.govind.ecommerce.repository.SellerRepository;
import com.govind.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Service
public class CustomUserServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;
    private final SellerRepository sellerRepository;

    private static final String SELLER_PREFIX = "seller_";

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        if (username == null || username.trim().isEmpty()) {
            throw new UsernameNotFoundException(
                    "Username/email is required"
            );
        }

        username = username.trim().toLowerCase();

        /*
         * ----------------------------------------------------
         * SELLER LOGIN WITH seller_ PREFIX
         * ----------------------------------------------------
         *
         * Example:
         *
         * seller_manognamaggidi@gmail.com
         *
         * Remove seller_ and search seller table.
         */
        if (username.startsWith(SELLER_PREFIX)) {

            String actualUsername =
                    username.substring(SELLER_PREFIX.length());

            Seller seller =
                    sellerRepository.findByEmail(actualUsername);

            if (seller != null) {

                return buildUserDetails(
                        seller.getEmail(),
                        seller.getPassword(),
                        seller.getRole()
                );
            }

            throw new UsernameNotFoundException(
                    "Seller not found with email: "
                            + actualUsername
            );
        }

        /*
         * ----------------------------------------------------
         * NORMAL LOGIN
         * ----------------------------------------------------
         *
         * First search the USER table.
         */
        User user =
                userRepository.findByEmail(username);

        if (user != null) {

            return buildUserDetails(
                    user.getEmail(),
                    user.getPassword(),
                    user.getRole()
            );
        }

        /*
         * ----------------------------------------------------
         * SELLER LOGIN WITHOUT PREFIX
         * ----------------------------------------------------
         *
         * Your current frontend sends:
         *
         * manognamaggidi@gmail.com
         *
         * without seller_.
         *
         * Therefore, if the email was not found in the
         * user table, check the seller table.
         */
        Seller seller =
                sellerRepository.findByEmail(username);

        if (seller != null) {

            return buildUserDetails(
                    seller.getEmail(),
                    seller.getPassword(),
                    seller.getRole()
            );
        }

        /*
         * Neither user nor seller exists.
         */
        throw new UsernameNotFoundException(
                "User or seller not found with email: "
                        + username
        );
    }

    private UserDetails buildUserDetails(
            String email,
            String password,
            USER_ROLE role
    ) {

        if (role == null) {
            role = USER_ROLE.ROLE_CUSTOMER;
        }

        List<GrantedAuthority> authorityList =
                new ArrayList<>();

        authorityList.add(
                new SimpleGrantedAuthority(
                        role.toString()
                )
        );

        return new org.springframework.security.core.userdetails.User(
                email,
                password,
                authorityList
        );
    }
}