package com.stockmanager.stockmanager;


import com.stockmanager.userservice.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        // Simuler l'injection de propriétés avec une clé de 256 bits (32 octets)
        ReflectionTestUtils.setField(jwtUtil, "secretKey", "test-secret-key-for-jwt-testing-256-bits-secure");
        ReflectionTestUtils.setField(jwtUtil, "expirationTime", 3600000L);
    }

    @Test
    void generateToken_ShouldReturnToken_WhenUsernameIsValid() {
        String token = jwtUtil.generateToken("testuser");
        assertNotNull(token);
        assertTrue(token.startsWith("eyJ"));
    }

    @Test
    void generateToken_ShouldReturnNull_WhenUsernameIsNull() {
        String token = jwtUtil.generateToken(null);
        assertNull(token);
    }

    @Test
    void extractUsername_ShouldReturnUsername_WhenTokenIsValid() {
        String token = jwtUtil.generateToken("testuser");
        String username = jwtUtil.extractUsername(token);
        assertEquals("testuser", username);
    }

    @Test
    void validateToken_ShouldReturnTrue_WhenTokenIsValid() {
        String token = jwtUtil.generateToken("testuser");
        UserDetails mockUserDetails = mock(UserDetails.class);
        when(mockUserDetails.getUsername()).thenReturn("testuser");
        boolean isValid = jwtUtil.validateToken("testuser", mockUserDetails, token);
        assertTrue(isValid);
    }
}