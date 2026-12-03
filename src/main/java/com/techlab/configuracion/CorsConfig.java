package com.techlab.configuracion;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// CORS: por seguridad, el navegador bloquea que una página llame a una API de otro origen
// (otro dominio o puerto) salvo que la API lo permita. Acá se permite al front llamar a /api/**.
// Configuración global (vale para todos los controllers), como muestra la Clase 14.
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(
                        "http://localhost:5500",          // Live Server de VS Code
                        "http://127.0.0.1:5500",          // Live Server de VS Code
                        "https://lmardardjian.github.io") // front publicado en GitHub Pages
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE");
    }
}
