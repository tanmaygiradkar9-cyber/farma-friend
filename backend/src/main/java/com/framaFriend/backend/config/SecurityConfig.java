package com.framaFriend.backend.config;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.framaFriend.backend.repository.UserRepository;
import com.framaFriend.backend.security.JwtAuthenticationFilter;
import com.framaFriend.backend.security.JwtService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http, JwtService jwtService,UserRepository userRepository) throws Exception {
                http
                                .cors(Customizer.withDefaults())
                                // Stateless token API: no cookies or sessions, so CSRF protection is not needed
                                .csrf(AbstractHttpConfigurer::disable)
                                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                                .authorizeHttpRequests(auth -> auth
                                                // Public: sign up and log in
                                                .requestMatchers(HttpMethod.POST, "/api/users/register",
                                                                "/api/users/login")
                                                .permitAll()

                                                // Products: farmer routes come BEFORE the public GET, because
                                                // "/api/products/mine" would otherwise match "/api/products/{id}"
                                                .requestMatchers(HttpMethod.GET, "/api/products/mine").hasRole("FARMER")
                                                .requestMatchers(HttpMethod.POST, "/api/products").hasRole("FARMER")
                                                .requestMatchers(HttpMethod.PUT, "/api/products/{id}").hasRole("FARMER")
                                                .requestMatchers(HttpMethod.DELETE, "/api/products/{id}")
                                                .hasAnyRole("FARMER", "ADMIN")
                                                .requestMatchers(HttpMethod.GET, "/api/products/{id}/price-insight")
                                                .hasAnyRole("FARMER", "ADMIN")
                                                // Public: browsing the product list and one product
                                                .requestMatchers(HttpMethod.GET, "/api/products", "/api/products/{id}")
                                                .permitAll()

                                                // Mandi prices: only admins can set them
                                                .requestMatchers(HttpMethod.POST, "/api/mandi-prices").hasRole("ADMIN")

                                                // Inventory: farmers add stock; direct reduce is admin-only
                                                .requestMatchers(HttpMethod.POST, "/api/inventory").hasRole("FARMER")
                                                .requestMatchers(HttpMethod.PUT,
                                                                "/api/inventory/product/{productId}/add")
                                                .hasRole("FARMER")
                                                .requestMatchers(HttpMethod.PUT,
                                                                "/api/inventory/product/{productId}/reduce")
                                                .hasRole("ADMIN")

                                                // Cart: buyers only (the cart belongs to the logged-in buyer)
                                                .requestMatchers("/api/cart", "/api/cart/**").hasRole("BUYER")

                                                // Orders
                                                .requestMatchers(HttpMethod.POST, "/api/orders").hasRole("BUYER")
                                                .requestMatchers(HttpMethod.GET, "/api/orders/my").hasRole("BUYER")
                                                .requestMatchers(HttpMethod.GET, "/api/orders/farmer").hasRole("FARMER")
                                                .requestMatchers(HttpMethod.PUT, "/api/orders/{id}/status")
                                                .hasAnyRole("FARMER", "ADMIN")
                                                .requestMatchers(HttpMethod.PUT, "/api/orders/{id}/cancel")
                                                .hasAnyRole("BUYER", "ADMIN")

                                                // Pre-bookings
                                                .requestMatchers(HttpMethod.POST, "/api/prebookings").hasRole("BUYER")
                                                .requestMatchers(HttpMethod.GET, "/api/prebookings/my").hasRole("BUYER")
                                                .requestMatchers(HttpMethod.PUT, "/api/prebookings/{id}/cancel")
                                                .hasRole("BUYER")
                                                .requestMatchers(HttpMethod.PUT, "/api/prebookings/{id}/convert")
                                                .hasAnyRole("FARMER", "ADMIN")
                                                .requestMatchers(HttpMethod.GET, "/api/prebookings/product/{productId}",
                                                                "/api/prebookings/product/{productId}/demand")
                                                .hasAnyRole("FARMER", "ADMIN")
                                                .requestMatchers(HttpMethod.PUT,
                                                                "/api/prebookings/product/{productId}/harvest-failed")
                                                .hasAnyRole("FARMER", "ADMIN")

                                                // Manual triggers for the nightly jobs
                                                .requestMatchers(HttpMethod.POST, "/api/admin/jobs/**").hasRole("ADMIN")

                                                // Farmer dashboard
                                                .requestMatchers(HttpMethod.GET, "/api/dashboard/farmer")
                                                .hasRole("FARMER")
                                                // Payments: buyers only
                                                .requestMatchers(HttpMethod.POST,
                                                                "/api/payments/checkout/{checkoutId}/pay")
                                                .hasRole("BUYER")
                                                .requestMatchers(HttpMethod.GET, "/api/payments/my").hasRole("BUYER")
                                                // Everything else needs a valid login (must stay the last rule)
                                                // Addresses: buyers only
                                                .requestMatchers("/api/addresses", "/api/addresses/**").hasRole("BUYER")


                                                                        // Product images: public to view, only the farmer uploads or removes
                        .requestMatchers(HttpMethod.GET, "/api/images/{filename}").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/api/products/{id}/image").hasRole("FARMER")
                        .requestMatchers(HttpMethod.DELETE, "/api/products/{id}/image").hasRole("FARMER")
                                                .anyRequest().authenticated())
                                .exceptionHandling(ex -> ex
                                                .authenticationEntryPoint(
                                                                (request, response, e) -> writeError(request, response,
                                                                                HttpServletResponse.SC_UNAUTHORIZED,
                                                                                "Authentication required"))
                                                .accessDeniedHandler((request, response, e) -> writeError(request,
                                                                response,
                                                                HttpServletResponse.SC_FORBIDDEN,
                                                                "You do not have permission to do this")))
                                .addFilterBefore(new JwtAuthenticationFilter(jwtService,userRepository),
                                                UsernamePasswordAuthenticationFilter.class);

                return http.build();
        }

        // Which browser origins may call this API (the React dev server for now)
        @Bean
        public CorsConfigurationSource corsConfigurationSource(
                        @Value("${app.cors.allowed-origins}") List<String> allowedOrigins) {

                CorsConfiguration config = new CorsConfiguration();
                config.setAllowedOrigins(allowedOrigins);
                config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
                config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
                config.setMaxAge(3600L);
                        // Lets the browser's JavaScript read the Retry-After header
        config.setExposedHeaders(List.of("Retry-After"));

                UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
                source.registerCorsConfiguration("/api/**", config);
                return source;
        }

        // Writes the same JSON shape as GlobalExceptionHandler, for errors raised
        // inside the security filters
        private static void writeError(HttpServletRequest request, HttpServletResponse response,
                        int status, String message) throws IOException {
                response.setStatus(status);
                response.setContentType("application/json");
                // Escape quotes and backslashes so the path can never break the JSON
                String path = request.getRequestURI().replace("\\", "\\\\").replace("\"", "\\\"");
                response.getWriter().write("{\"timestamp\":\"" + LocalDateTime.now() + "\",\"status\":" + status
                                + ",\"error\":\"" + message + "\",\"path\":\"" + path + "\"}");
        }
}