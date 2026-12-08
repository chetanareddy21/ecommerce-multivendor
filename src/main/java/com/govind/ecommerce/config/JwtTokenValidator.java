package com.govind.ecommerce.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.util.List;

public class JwtTokenValidator extends OncePerRequestFilter {

    private final SecretKey key;

    public JwtTokenValidator(SecretKey key) {
        this.key = key;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authorizationHeader =
                request.getHeader("Authorization");

        // No JWT provided
        if (authorizationHeader == null ||
                authorizationHeader.isBlank()) {

            filterChain.doFilter(request, response);
            return;
        }

        // Check Bearer format
        if (!authorizationHeader.startsWith("Bearer ")) {

            throw new BadCredentialsException(
                    "Invalid Authorization header"
            );
        }

        String jwt =
                authorizationHeader.substring(7).trim();

        // Empty token
        if (jwt.isEmpty()) {

            throw new BadCredentialsException(
                    "JWT token is empty"
            );
        }

        try {

            Claims claims =
                    Jwts.parser()
                            .verifyWith(key)
                            .build()
                            .parseSignedClaims(jwt)
                            .getPayload();

            String email =
                    String.valueOf(
                            claims.get("email")
                    );

            String authorities =
                    String.valueOf(
                            claims.get("authorities")
                    );

            List<GrantedAuthority> auths =
                    AuthorityUtils
                            .commaSeparatedStringToAuthorityList(
                                    authorities
                            );

            Authentication authentication =
                    new UsernamePasswordAuthenticationToken(
                            email,
                            null,
                            auths
                    );

            SecurityContextHolder
                    .getContext()
                    .setAuthentication(authentication);

        } catch (Exception e) {

            throw new BadCredentialsException(
                    "Invalid JWT Token..."
            );
        }

        filterChain.doFilter(request, response);
    }
}