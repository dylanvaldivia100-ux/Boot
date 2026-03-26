package com.bank.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Configuración de seguridad del auth-service.
 * Provee el encoder de contraseñas con BCrypt.
 */
@Configuration
public class JwtConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        // strength=10 para producción, strength=4 para desarrollo
        return new BCryptPasswordEncoder(4);
    }
}
