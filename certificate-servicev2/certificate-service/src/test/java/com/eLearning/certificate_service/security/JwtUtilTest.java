package com.eLearning.certificate_service.security;

import com.elearning.certificate_service.security.JwtUtil;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    // Use a 256-bit (32+ chars) secret for HS256
    private static final String TEST_SECRET = "this_is_a_very_long_test_secret_key_32_bytes_min";

    @BeforeEach
    void setUp() throws Exception {
        jwtUtil = new JwtUtil();

        // Inject the secret (mimics @Value("${jwt.secret}"))
        Field secretField = JwtUtil.class.getDeclaredField("secret");
        secretField.setAccessible(true);
        secretField.set(jwtUtil, TEST_SECRET);
    }

    @Test
    void generateToken_and_extractUsername_shouldWork() {
        String username = "alice";
        String token = jwtUtil.generateToken(username);
        assertNotNull(token);

        String extracted = jwtUtil.extractUsername(token);
        assertEquals(username, extracted);
    }

    @Test
    void isTokenValid_validToken_returnsTrue() {
        String token = jwtUtil.generateToken("bob");
        assertTrue(jwtUtil.isTokenValid(token));
    }

    @Test
    void isTokenValid_invalidToken_returnsFalse() {
        String invalid = "not-a-jwt";
        assertFalse(jwtUtil.isTokenValid(invalid));
    }

    @Test
    void extractClaims_containsExpectedSubject() {
        String token = jwtUtil.generateToken("carol");
        Claims claims = jwtUtil.extractClaims(token);
        assertEquals("carol", claims.getSubject());
        assertNotNull(claims.getIssuedAt());
        assertNotNull(claims.getExpiration());
    }
}