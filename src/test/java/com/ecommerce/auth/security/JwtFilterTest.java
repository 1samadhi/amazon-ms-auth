package com.ecommerce.auth.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.impl.DefaultClaims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JwtFilterTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void doFilterInternal_deberiaAutenticarBearerTokenValido() throws Exception {
        Claims claims = new DefaultClaims();
        claims.setSubject("test@mail.com");
        claims.put("role", "ADMIN");
        when(request.getHeader("Authorization")).thenReturn("Bearer token.jwt");
        when(jwtService.validateToken("token.jwt")).thenReturn(true);
        when(jwtService.extractClaims("token.jwt")).thenReturn(claims);

        new JwtFilter(jwtService).doFilterInternal(request, response, filterChain);

        assertEquals("test@mail.com",
                SecurityContextHolder.getContext().getAuthentication().getName());
        assertEquals("ROLE_ADMIN", SecurityContextHolder.getContext().getAuthentication()
                .getAuthorities().iterator().next().getAuthority());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilterInternal_noDeberiaAutenticarTokenInvalido() throws Exception {
        when(request.getHeader("Authorization")).thenReturn("Bearer token.invalido");
        when(jwtService.validateToken("token.invalido")).thenReturn(false);

        new JwtFilter(jwtService).doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilterInternal_deberiaContinuarSinAuthorization() throws Exception {
        new JwtFilter(jwtService).doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilterInternal_deberiaIgnorarEsquemaQueNoEsBearer() throws Exception {
        when(request.getHeader("Authorization")).thenReturn("Basic credenciales");

        new JwtFilter(jwtService).doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilterInternal_noDeberiaReemplazarAutenticacionExistente() throws Exception {
        when(request.getHeader("Authorization")).thenReturn("Bearer token.jwt");
        UsernamePasswordAuthenticationToken existingAuthentication =
                new UsernamePasswordAuthenticationToken("existente@mail.com", null);
        SecurityContextHolder.getContext().setAuthentication(existingAuthentication);

        new JwtFilter(jwtService).doFilterInternal(request, response, filterChain);

        assertEquals(existingAuthentication,
                SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilterInternal_noDeberiaAutenticarTokenSinRol() throws Exception {
        Claims claims = new DefaultClaims();
        claims.setSubject("test@mail.com");
        when(request.getHeader("Authorization")).thenReturn("Bearer token.jwt");
        when(jwtService.validateToken("token.jwt")).thenReturn(true);
        when(jwtService.extractClaims("token.jwt")).thenReturn(claims);

        new JwtFilter(jwtService).doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }
}
