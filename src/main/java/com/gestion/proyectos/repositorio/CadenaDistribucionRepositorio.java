package com.gestion.proyectos.repositorio;

import com.gestion.proyectos.modelo.CadenaDistribucion;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface CadenaDistribucionRepositorio extends MongoRepository<CadenaDistribucion, String> {

    Optional<CadenaDistribucion> findByCorreoDistribuidor(String correoDistribuidor);

    List<CadenaDistribucion> findByCorreosCompradoresContaining(String correoComprador);
}
