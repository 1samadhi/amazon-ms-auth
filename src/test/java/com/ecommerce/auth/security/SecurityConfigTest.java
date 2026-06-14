package com.ecommerce.auth.security;

import com.ecommerce.auth.controller.AuthController;
import com.ecommerce.auth.service.AuthService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.impl.DefaultClaims;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, JwtFilter.class})
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtService jwtService;

    @Test
    void validate_deberiaResponderUnauthorizedSinToken() throws Exception {
        mockMvc.perform(get("/api/auth/validate"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void login_deberiaPermanecerPublico() throws Exception {
        when(authService.login("test@mail.com", "123456"))
                .thenReturn(Map.of("token", "token.jwt", "role", "USER"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "test@mail.com",
                                  "password": "123456"
                                }
                                """))
                .andExpect(status().isOk());
    }

    @Test
    void validate_deberiaResponderUsuarioDelTokenValido() throws Exception {
        Claims claims = new DefaultClaims();
        claims.setSubject("test@mail.com");
        claims.put("role", "ADMIN");
        when(jwtService.validateToken("token.jwt")).thenReturn(true);
        when(jwtService.extractClaims("token.jwt")).thenReturn(claims);

        mockMvc.perform(get("/api/auth/validate")
                        .header("Authorization", "Bearer token.jwt"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@mail.com"))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }
}
