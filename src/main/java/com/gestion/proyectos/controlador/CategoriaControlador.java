package com.gestion.proyectos.controlador;

import com.gestion.proyectos.modelo.Categoria;
import com.gestion.proyectos.repositorio.CategoriaRepositorio;
import com.gestion.proyectos.repositorio.ProductoRepositorio;

import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controlador de categorías.
 */
@Controller
@RequestMapping("/categorias")
public class CategoriaControlador {

    private final CategoriaRepositorio repositorio;
    private final ProductoRepositorio  productoRepositorio;

    public CategoriaControlador(CategoriaRepositorio repositorio,
                                 ProductoRepositorio productoRepositorio) {
        this.repositorio         = repositorio;
        this.productoRepositorio = productoRepositorio;
    }

    // ── Listar (vista HTML) ──────────────────────────────────────────────────

    @GetMapping
    public String listar(Model model) {
        List<Categoria> todas = repositorio.findAll();
        model.addAttribute("categorias", todas);
        model.addAttribute("categoria",  new Categoria());

        // Conteo de productos por categoría
        Map<String, Long> conteoPorCategoria = new HashMap<>();
        todas.forEach(cat ->
            conteoPorCategoria.put(
                cat.getId(),
                (long) productoRepositorio.findByIdCategoria(cat.getId()).size()
            )
        );
        model.addAttribute("conteoPorCategoria", conteoPorCategoria);

        return "categorias";
    }

    // ── API REST: lista todas las categorías activas (JSON) ──────────────────
    // Usada por el select de productos en el home y en el admin

    @GetMapping("/api")
    @ResponseBody
    public ResponseEntity<List<Categoria>> listarActivas() {
        return ResponseEntity.ok(repositorio.findByActivaTrue());
    }

    // ── Guardar (crear / editar) ─────────────────────────────────────────────

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Categoria categoria,
                          RedirectAttributes redir) {

        boolean esNueva = categoria.getId() == null || categoria.getId().isBlank();
        if (esNueva) {
            categoria.setId(null);
        }

        if (categoria.getNombre() == null || categoria.getNombre().isBlank()) {
            redir.addFlashAttribute("error", "El nombre de la categoría es obligatorio.");
            return "redirect:/categorias";
        }

        // Validar nombre duplicado solo al crear
        if (esNueva && repositorio.existsByNombreIgnoreCase(categoria.getNombre().trim())) {
            redir.addFlashAttribute("error",
                "Ya existe una categoría con el nombre \"" + categoria.getNombre() + "\".");
            return "redirect:/categorias";
        }

        // Generar slug si no viene del form
        if (categoria.getSlug() == null || categoria.getSlug().isBlank()) {
            String slug = Categoria.generarSlug(categoria.getNombre());
            if (repositorio.existsBySlug(slug)) {
                slug = slug + "-" + System.currentTimeMillis() % 10000;
            }
            categoria.setSlug(slug);
        }

        repositorio.save(categoria);
        redir.addFlashAttribute("exito", "Categoría guardada correctamente.");
        return "redirect:/categorias";
    }

    // ── Activar / desactivar ─────────────────────────────────────────────────

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/toggle/{id}")
    public String toggleActiva(@PathVariable @NonNull String id,
                               RedirectAttributes redir) {
        repositorio.findById(id).ifPresentOrElse(cat -> {
            cat.setActiva(!cat.isActiva());
            repositorio.save(cat);
            redir.addFlashAttribute("exito",
                "Categoría \"" + cat.getNombre() + "\" "
                + (cat.isActiva() ? "activada" : "desactivada") + ".");
        }, () -> redir.addFlashAttribute("error", "Categoría no encontrada."));
        return "redirect:/categorias";
    }

    // ── Eliminar ─────────────────────────────────────────────────────────────

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable @NonNull String id,
                           RedirectAttributes redir) {

        int productosVinculados = productoRepositorio.findByIdCategoria(id).size();
        if (productosVinculados > 0) {
            redir.addFlashAttribute("error",
                "No se puede eliminar: hay " + productosVinculados
                + " producto(s) asignado(s). Reasígnalos o desactiva la categoría.");
            return "redirect:/categorias";
        }

        repositorio.deleteById(id);
        redir.addFlashAttribute("exito", "Categoría eliminada.");
        return "redirect:/categorias";
    }
}
