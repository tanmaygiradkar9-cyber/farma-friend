package com.framaFriend.backend;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.framaFriend.backend.entity.Role;
import com.framaFriend.backend.entity.User;
import com.framaFriend.backend.security.JwtService;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;

public class JwtServiceTest {

    private static final String SECRET="test-secret-key-test-secret-key-test-secret-key-1234";


    private User farmer() {
        User user = new User();
        user.setId(7L);
        user.setEmail("farmer@mail.com");
        user.setRole(Role.FARMER);
        return user;
    }

     @Test
    void tokenContainsUserIdEmailAndRole() {
        JwtService jwt = new JwtService(SECRET, 60_000);

        Claims claims = jwt.parse(jwt.generateToken(farmer()));

        assertEquals("7", claims.getSubject());
        assertEquals("farmer@mail.com", claims.get("email", String.class));
        assertEquals("FARMER", claims.get("role", String.class));
    }

    @Test
    void tamperedTokenIsRejected() {
        JwtService jwt = new JwtService(SECRET, 60_000);
        String token = jwt.generateToken(farmer());

        // Change one character inside the signature
        int i = token.length() - 5;
        char changed = token.charAt(i) == 'A' ? 'B' : 'A';
        String tampered = token.substring(0, i) + changed + token.substring(i + 1);

        assertThrows(JwtException.class, () -> jwt.parse(tampered));
    }


     @Test
    void expiredTokenIsRejected() {
        // A negative lifetime creates a token that is already expired
        JwtService jwt = new JwtService(SECRET, -1000);

        String token = jwt.generateToken(farmer());

        assertThrows(JwtException.class, () -> jwt.parse(token));
    }



    @Test
    void tokenSignedWithAnotherKeyIsRejected() {
        JwtService issuer = new JwtService(SECRET, 60_000);
        JwtService other = new JwtService("another-secret-key-another-secret-key-another-1234", 60_000);

        String token = issuer.generateToken(farmer());

        assertThrows(JwtException.class, () -> other.parse(token));
    }
    
}
