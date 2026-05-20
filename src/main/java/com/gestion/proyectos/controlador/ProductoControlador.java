package com.gestion.proyectos.controlador;

import com.gestion.proyectos.modelo.Categoria;
import com.gestion.proyectos.modelo.Producto;
import com.gestion.proyectos.repositorio.CategoriaRepositorio;
import com.gestion.proyectos.repositorio.ProductoRepositorio;
import com.gestion.proyectos.servicio.CloudinaryServicio;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.lang.NonNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/productos")
public class ProductoControlador {

    private final ProductoRepositorio  productoRepositorio;
    private final CategoriaRepositorio categoriaRepositorio;
    private final CloudinaryServicio   cloudinaryServicio;

    private static final int PAGE_SIZE = 20;

    public ProductoControlador(ProductoRepositorio productoRepositorio,
                               CategoriaRepositorio categoriaRepositorio,
                               CloudinaryServicio cloudinaryServicio) {
        this.productoRepositorio  = productoRepositorio;
        this.categoriaRepositorio = categoriaRepositorio;
        this.cloudinaryServicio   = cloudinaryServicio;
    }

    @GetMapping
    public String listar(@RequestParam(defaultValue = "0") int page,
                         @AuthenticationPrincipal UserDetails user,
                         Model model) {

        boolean esVendedor = user.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_VENDEDOR"));

        Page<Producto> pag;
        if (esVendedor) {
            pag = productoRepositorio.findByIdVendedor(
                    user.getUsername(),
                    PageRequest.of(page, PAGE_SIZE, Sort.by("nombre").ascending()));
            model.addAttribute("modoVendedor", true);
        } else {
            pag = productoRepositorio.findAll(
                    PageRequest.of(page, PAGE_SIZE, Sort.by("nombre").ascending()));
        }

        model.addAttribute("productos",    pag.getContent());
        model.addAttribute("paginaActual", pag.getNumber());
        model.addAttribute("totalPaginas", pag.getTotalPages());
        model.addAttribute("producto",     new Producto());

        // Todas las categorías para el select del formulario
        List<Categoria> categorias = categoriaRepositorio.findAll();
        model.addAttribute("categorias", categorias);

        // Mapa id → nombre para el lookup seguro en la tabla (evita th:each anidado)
        Map<String, String> nombreCategoria = categorias.stream()
                .filter(c -> c.getId() != null && c.getNombre() != null)
                .collect(Collectors.toMap(Categoria::getId, Categoria::getNombre));
        model.addAttribute("nombreCategoria", nombreCategoria);

        return "productos";
    }

    @SuppressWarnings("null")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Producto producto,
                          @RequestParam(value = "imagenArchivo", required = false) MultipartFile imagenArchivo,
                          @AuthenticationPrincipal UserDetails user,
                          RedirectAttributes redir) {

        if (producto.getId() != null && producto.getId().isBlank()) {
            producto.setId(null);
        }
        if (producto.getNombre() == null || producto.getNombre().isBlank()) {
            redir.addFlashAttribute("error", "El nombre del producto es obligatorio.");
            return "redirect:/productos";
        }
        if (producto.getIdCategoria() != null && producto.getIdCategoria().isBlank()) {
            producto.setIdCategoria(null);
        }

        boolean esVendedor = user.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_VENDEDOR"));

        if (esVendedor) {
            if (producto.getId() != null) {
                boolean esSuyo = productoRepositorio
                        .existsByIdAndIdVendedor(producto.getId(), user.getUsername());
                if (!esSuyo) {
                    redir.addFlashAttribute("error", "No tienes permiso para editar ese producto.");
                    return "redirect:/productos";
                }
            }
            producto.setIdVendedor(user.getUsername());
        }

        // ── Imagen ────────────────────────────────────────────────────────
        if (imagenArchivo != null && !imagenArchivo.isEmpty()) {
            try {
                if (producto.getId() != null) {
                    productoRepositorio.findById(producto.getId()).ifPresent(p -> {
                        if (p.getImagenUrl() != null && !p.getImagenUrl().isBlank()) {
                            cloudinaryServicio.eliminarImagen(p.getImagenUrl());
                        }
                    });
                }
                producto.setImagenUrl(cloudinaryServicio.subirImagen(imagenArchivo));
            } catch (Exception e) {
                redir.addFlashAttribute("error", "Error al subir la imagen: " + e.getMessage());
                return "redirect:/productos";
            }
        } else {
            // Conservar URL existente; si viene vacía, limpiarla
            if (producto.getImagenUrl() != null && producto.getImagenUrl().isBlank()) {
                producto.setImagenUrl(null);
            }
        }

        productoRepositorio.save(producto);
        redir.addFlashAttribute("exito", "Producto guardado correctamente.");
        return "redirect:/productos";
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable @NonNull String id,
                           @AuthenticationPrincipal UserDetails user,
                           RedirectAttributes redir) {

        boolean esVendedor = user.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_VENDEDOR"));

        if (esVendedor && !productoRepositorio.existsByIdAndIdVendedor(id, user.getUsername())) {
            redir.addFlashAttribute("error", "No tienes permiso para eliminar ese producto.");
            return "redirect:/productos";
        }

        productoRepositorio.findById(id).ifPresentOrElse(prod -> {
            if (prod.getImagenUrl() != null && !prod.getImagenUrl().isBlank()) {
                cloudinaryServicio.eliminarImagen(prod.getImagenUrl());
            }
            productoRepositorio.delete(prod);
            redir.addFlashAttribute("exito", "Producto eliminado.");
        }, () -> redir.addFlashAttribute("error", "Producto no encontrado."));

        return "redirect:/productos";
    }
}
