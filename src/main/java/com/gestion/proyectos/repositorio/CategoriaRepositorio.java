package com.gestion.proyectos.repositorio;

import com.gestion.proyectos.modelo.Categoria;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de categorías.
 *
 * Añade métodos de búsqueda por slug y por estado activo,
 * útiles para el catálogo público y la administración.
 */
public interface CategoriaRepositorio extends MongoRepository<Categoria, String> {

    /** Buscar por slug URL-safe (ej: "electronica"). */
    Optional<Categoria> findBySlug(String slug);

    /** Solo categorías visibles en el catálogo público. */
    List<Categoria> findByActivaTrue();

    /** Verificar si ya existe una categoría con ese nombre. */
    boolean existsByNombreIgnoreCase(String nombre);

    /** Verificar si ya existe una categoría con ese slug. */
    boolean existsBySlug(String slug);
}
