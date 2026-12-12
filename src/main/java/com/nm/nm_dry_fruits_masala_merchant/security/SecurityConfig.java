
package com.nm.nm_dry_fruits_masala_merchant.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import jakarta.servlet.DispatcherType;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> {})
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(auth -> auth

                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

                // Public authentication endpoints
                .requestMatchers(
                    "/api/auth/register",
                    "/api/auth/login"
                ).permitAll()

                
                    // Customers can view products
                    .requestMatchers(
                        HttpMethod.GET,
                        "/api/products"
                    ).permitAll()

                    // Customers can view categories
                    .requestMatchers(
                        HttpMethod.GET,
                        "/api/products/categories"
                    ).permitAll()

                    // Only Admin can add categories
                    .requestMatchers(
                        HttpMethod.POST,
                        "/api/products/categories"
                    ).hasRole("ADMIN")

                    // Only Admin can rename categories
                    .requestMatchers(
                        HttpMethod.PUT,
                        "/api/products/categories/**"
                    ).hasRole("ADMIN")

                    // Only Admin can delete categories
                    .requestMatchers(
                        HttpMethod.DELETE,
                        "/api/products/categories/**"
                    ).hasRole("ADMIN")


                // Only Admin can manage categories
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/categories"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/categories/**"
                ).hasRole("ADMIN")

                // Only Admin can manage products
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/products"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/products/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/products/**"
                ).hasRole("ADMIN")

                // Public Razorpay checkout endpoints
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/payment/create-order",
                    "/api/payment/verify"
                ).permitAll()

                // Only Admin can view all orders
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/orders"
                ).hasRole("ADMIN")

                                .requestMatchers(
                    "/api/auth/register",
                    "/api/auth/login",
                    "/api/auth/forgot-password",
                    "/api/auth/reset-password"
                ).permitAll()

                // Everything else requires authentication
                .anyRequest().authenticated()
            )
            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
