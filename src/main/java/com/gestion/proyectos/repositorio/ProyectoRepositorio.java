
package com.gestion.proyectos.repositorio;

import com.gestion.proyectos.modelo.Proyecto;
import org.springframework.data.mongodb.repository.MongoRepository;

// Repositorio de MongoDB para Proyecto
public interface ProyectoRepositorio extends MongoRepository<Proyecto, String> {
}
