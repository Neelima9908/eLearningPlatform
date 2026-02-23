package com.eLearning.certificate_service.security;

import com.elearning.certificate_service.security.JwtAuthenticationFilter;
import com.elearning.certificate_service.security.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtAuthenticationFilterTest {

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void doFilterInternal_noAuthHeader_doesNotAuthenticate() throws ServletException, IOException {
        JwtUtil jwtUtil = mock(JwtUtil.class);
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtUtil);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/secured");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilterInternal(request, response, chain);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertNull(auth);

        verify(chain, times(1)).doFilter(request, response);
        verifyNoInteractions(jwtUtil);
    }

    @Test
    void doFilterInternal_invalidToken_doesNotAuthenticate() throws ServletException, IOException {
        JwtUtil jwtUtil = mock(JwtUtil.class);
        when(jwtUtil.isTokenValid("bad.jwt")).thenReturn(false);

        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtUtil);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/secured");
        request.addHeader("Authorization", "Bearer bad.jwt");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilterInternal(request, response, chain);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertNull(auth);

        verify(jwtUtil).isTokenValid("bad.jwt");
        verify(chain, times(1)).doFilter(request, response);
    }

    @Test
    void doFilterInternal_validToken_setsAuthentication() throws ServletException, IOException {
        JwtUtil jwtUtil = mock(JwtUtil.class);
        when(jwtUtil.isTokenValid("good.jwt")).thenReturn(true);
        when(jwtUtil.extractUsername("good.jwt")).thenReturn("dave");

        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtUtil);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/secured");
        request.addHeader("Authorization", "Bearer good.jwt");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilterInternal(request, response, chain);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertEquals("dave", auth.getPrincipal());
        assertTrue(auth.getAuthorities().isEmpty()); // you created with List.of()

        verify(jwtUtil).isTokenValid("good.jwt");
        verify(jwtUtil).extractUsername("good.jwt");
        verify(chain, times(1)).doFilter(request, response);
    }

    @Test
    void shouldNotFilter_loginAndRegister_areExcluded() throws ServletException, IOException {
        JwtUtil jwtUtil = mock(JwtUtil.class);
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtUtil);

        MockHttpServletRequest login = new MockHttpServletRequest("POST", "/api/certificates/login");
        MockHttpServletRequest register = new MockHttpServletRequest("POST", "/api/certificates/register");
        MockHttpServletRequest other = new MockHttpServletRequest("GET", "/api/certificates/anything");

        assertTrue(filter.shouldNotFilter(login));
        assertTrue(filter.shouldNotFilter(register));
        assertFalse(filter.shouldNotFilter(other));
    }
}