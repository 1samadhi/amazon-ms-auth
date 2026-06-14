package com.ecommerce.auth.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private static final String SECRET =
            "esta_es_una_clave_secreta_muy_larga_y_segura_para_pruebas_2026";

    private final JwtService jwtService = new JwtService(SECRET);

    @Test
    void generateToken_deberiaCrearTokenValidoConEmailYRol() {
        String token = jwtService.generateToken("test@mail.com", "ADMIN");

        Claims claims = jwtService.extractClaims(token);

        assertTrue(jwtService.validateToken(token));
        assertEquals("test@mail.com", claims.getSubject());
        assertEquals("ADMIN", claims.get("role", String.class));
    }

    @Test
    void validateToken_deberiaRechazarTokenManipulado() {
        String token = jwtService.generateToken("test@mail.com", "USER");
        String manipulatedToken = token.substring(0, token.length() - 1) + "x";

        assertFalse(jwtService.validateToken(manipulatedToken));
    }

    @Test
    void validateToken_deberiaRechazarTextoQueNoEsJwt() {
        assertFalse(jwtService.validateToken("token-invalido"));
    }

    @Test
    void validateToken_deberiaRechazarTokenExpirado() {
        String expiredToken = Jwts.builder()
                .setSubject("test@mail.com")
                .claim("role", "USER")
                .setExpiration(new Date(System.currentTimeMillis() - 1000))
                .signWith(
                        Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)),
                        SignatureAlgorithm.HS256
                )
                .compact();

        assertFalse(jwtService.validateToken(expiredToken));
    }
}
