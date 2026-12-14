package com.cuevadeltintal.auth.configuracion;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuracion general del servicio web.
 */
@Configuration
public class ConfiguracionSeguridad implements WebMvcConfigurer {

    /** Cifrador BCrypt: genera un hash distinto cada vez y no se puede revertir. */
    @Bean
    public PasswordEncoder cifradorContrasenas() {
        return new BCryptPasswordEncoder();
    }

    /** Permite consumir el servicio desde el frontend React (Vite) en otro puerto. */
    @Override
    public void addCorsMappings(CorsRegistry registro) {
        registro.addMapping("/api/**")
                .allowedOrigins("http://localhost:5173", "http://localhost:4173")
                .allowedMethods("POST");
    }
}
