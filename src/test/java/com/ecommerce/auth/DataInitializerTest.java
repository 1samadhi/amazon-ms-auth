package com.ecommerce.auth;

import com.ecommerce.auth.model.User;
import com.ecommerce.auth.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DataInitializerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Test
    void run_deberiaCrearAdminCuandoNoExiste() {
        when(userRepository.findByEmail("admin@amazon.cl")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("Admin1234")).thenReturn("hash_seguro");

        new DataInitializer(userRepository, passwordEncoder).run();

        verify(userRepository).save(any(User.class));
    }

    @Test
    void run_noDeberiaCrearAdminCuandoYaExiste() {
        User admin = new User("admin@amazon.cl", "hash_seguro", "ADMIN");
        when(userRepository.findByEmail("admin@amazon.cl")).thenReturn(Optional.of(admin));

        new DataInitializer(userRepository, passwordEncoder).run();

        verify(userRepository, never()).save(any(User.class));
    }
}
