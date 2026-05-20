
package com.gestion.proyectos.servicio;

import com.gestion.proyectos.modelo.Proyecto;
import com.gestion.proyectos.repositorio.ProyectoRepositorio;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

// Esta clase contiene la lógica del negocio
@Service
public class ProyectoServicio {

    // Se usa el repositorio para acceder a la base de datos
    private final ProyectoRepositorio repositorio;

    public ProyectoServicio(ProyectoRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    // Retorna la lista de todos los proyectos
    public List<Proyecto> listar() {
        return repositorio.findAll();
    }

    // Guarda un proyecto en la base de datos
    public void guardar(Proyecto proyecto) {
        repositorio.save(Objects.requireNonNull(proyecto, "proyecto no puede ser null"));
    }

    // Elimina un proyecto según su id
    public void eliminar(String id) {
        repositorio.deleteById(Objects.requireNonNull(id, "id no puede ser null"));
    }
}
