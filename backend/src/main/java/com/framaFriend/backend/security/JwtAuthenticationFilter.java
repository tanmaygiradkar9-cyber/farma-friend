package com.framaFriend.backend.security;

import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.framaFriend.backend.entity.User;
import com.framaFriend.backend.repository.UserRepository;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

// Not a @Component on purpose: it is created inside SecurityConfig only
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain chain) throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            try {
                Claims claims = jwtService.parse(header.substring(7));
                User user = userRepository.findById(Long.valueOf(claims.getSubject())).orElse(null);

                if (user != null && !issuedBeforePasswordChange(claims, user)) {
                    // The role comes from the database, so a role change applies immediately
                    AuthenticatedUser principal = new AuthenticatedUser(user.getId(), user.getEmail(), user.getRole());

                    // Spring's hasRole("FARMER") looks for the authority "ROLE_FARMER"
                    SecurityContextHolder.getContext().setAuthentication(
                            new UsernamePasswordAuthenticationToken(principal, null,
                                    List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))));
                }
            } catch (JwtException | IllegalArgumentException e) {
                // Invalid or expired token: leave the context empty, so protected URLs answer 401
                SecurityContextHolder.clearContext();
            }
        }

        chain.doFilter(request, response);
    }

    // A token is too old if it was issued before the last password change
    private boolean issuedBeforePasswordChange(Claims claims, User user) {
        if (user.getPasswordChangedAt() == null) {
            return false;
        }
        // Token times only have second precision, so the change time is cut to seconds too
        Instant changedAt = user.getPasswordChangedAt().atZone(ZoneId.systemDefault())
                .toInstant().truncatedTo(ChronoUnit.SECONDS);
        return claims.getIssuedAt().toInstant().isBefore(changedAt);
    }
}