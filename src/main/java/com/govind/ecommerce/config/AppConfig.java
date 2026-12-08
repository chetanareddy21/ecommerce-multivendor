package com.govind.ecommerce.config;

import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.io.Decoders;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import javax.crypto.SecretKey;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class AppConfig {

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            SecretKey jwtSigningKey
    ) throws Exception {

        http
                .sessionManagement(management ->
                        management.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(authorize ->
                        authorize

                                // Public APIs
                                .requestMatchers(
                                        "/sellers/login",
                                        "/sellers",
                                        "/sellers/verify/**",
                                        "/auth/**",
                                        "/api/products/*/reviews"
                                ).permitAll()

                                // Everything under /api requires login
                                .requestMatchers("/api/**")
                                .authenticated()

                                // Other endpoints
                                .anyRequest()
                                .permitAll()
                )

                .addFilterBefore(
                        new JwtTokenValidator(jwtSigningKey),
                        BasicAuthenticationFilter.class
                )

                .csrf(csrf ->
                        csrf.disable()
                )

                .cors(cors ->
                        cors.configurationSource(
                                corsConfigurationSource()
                        )
                );

        return http.build();
    }

    private CorsConfigurationSource corsConfigurationSource() {

        return new CorsConfigurationSource() {

            @Override
            public CorsConfiguration getCorsConfiguration(
                    HttpServletRequest request
            ) {

                CorsConfiguration cfg =
                        new CorsConfiguration();

                cfg.setAllowedOrigins(List.of(frontendUrl));

                cfg.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

                cfg.setAllowedHeaders(List.of("*"));

                cfg.setAllowCredentials(true);

                cfg.setExposedHeaders(List.of("Authorization"));

                cfg.setMaxAge(3600L);

                return cfg;
            }
        };
    }

    @Bean
    SecretKey jwtSigningKey(@Value("${jwt.secret}") String base64Secret) {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(base64Secret));
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}