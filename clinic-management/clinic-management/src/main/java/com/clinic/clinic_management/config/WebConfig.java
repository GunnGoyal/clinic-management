package com.clinic.clinic_management.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJwYXRpZW50NiIsInJvbGVzIjpbIlJPTEVfUEFUSUVOVCJdLCJpYXQiOjE3NTgwOTk2MjYsImV4cCI6MTc1ODE4NjAyNn0.xJuqXdIw-cBoNZCv2vQShhLtCrlX1RZHoo57uDbi3uhVh30zgzIoFD6SXz8d4qH_lMC3ez5AG_czWbLK1BjPXw
@Configuration
public class WebConfig {
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                        .allowedOrigins("http://localhost:3000")
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true);
            }
        };
    }
}
