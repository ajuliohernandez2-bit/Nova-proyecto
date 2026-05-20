package com.gestion.proyectos.repositorio;

import com.gestion.proyectos.modelo.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.lang.NonNull;

import java.util.List;

public interface ProductoRepositorio extends MongoRepository<Producto, String> {

    List<Producto> findByIdCategoria(String idCategoria);

    /** Paginación para home y catálogo */
    @NonNull
    Page<Producto> findAll(@NonNull Pageable pageable);

    /** Búsqueda por nombre (insensible a mayúsculas) con paginación */
    @Query("{ 'nombre': { $regex: ?0, $options: 'i' } }")
    Page<Producto> findByNombreContaining(String nombre, Pageable pageable);

    /** Filtro por categoría con paginación */
    Page<Producto> findByIdCategoria(String idCategoria, Pageable pageable);

    /** Búsqueda + categoría con paginación */
    @Query("{ 'nombre': { $regex: ?0, $options: 'i' }, 'idCategoria': ?1 }")
    Page<Producto> findByNombreContainingAndIdCategoria(String nombre, String idCategoria, Pageable pageable);

    // ── Consultas por vendedor ────────────────────────────────────────────────

    /** Todos los productos de un vendedor con paginación */
    Page<Producto> findByIdVendedor(String idVendedor, Pageable pageable);

    /** Productos de un vendedor filtrados por nombre */
    @Query("{ 'idVendedor': ?1, 'nombre': { $regex: ?0, $options: 'i' } }")
    Page<Producto> findByNombreContainingAndIdVendedor(String nombre, String idVendedor, Pageable pageable);

    /** Verificar si un producto pertenece a un vendedor */
    boolean existsByIdAndIdVendedor(String id, String idVendedor);
}
