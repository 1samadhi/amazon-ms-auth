package com.ecommerce.auth.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class UserTest {

    @Test
    void setters_deberianActualizarCampos() {
        User user = new User();

        user.setEmail("test@mail.com");
        user.setPassword("password");
        user.setRole("USER");

        assertNull(user.getId());
        assertEquals("test@mail.com", user.getEmail());
        assertEquals("password", user.getPassword());
        assertEquals("USER", user.getRole());
    }
}
