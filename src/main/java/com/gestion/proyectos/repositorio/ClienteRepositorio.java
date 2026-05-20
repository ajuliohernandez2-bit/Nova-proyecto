package com.gestion.proyectos.repositorio;

import com.gestion.proyectos.modelo.Cliente;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ClienteRepositorio extends MongoRepository<Cliente, String> {

    Optional<Cliente> findByCorreo(String correo);

    List<Cliente> findByRol(String rol);

    boolean existsByCorreo(String correo);
}
