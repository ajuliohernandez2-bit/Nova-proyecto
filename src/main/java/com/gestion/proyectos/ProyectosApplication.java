package com.gestion.proyectos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@SpringBootApplication
@EnableMethodSecurity   
public class ProyectosApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProyectosApplication.class, args);
    }
}
