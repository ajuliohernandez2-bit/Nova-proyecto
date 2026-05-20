package com.gestion.proyectos.repositorio;

import com.gestion.proyectos.modelo.Carrito;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface CarritoRepositorio extends MongoRepository<Carrito, String> {

    Optional<Carrito> findByIdCliente(String idCliente);
}
