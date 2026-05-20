package com.gestion.proyectos.controlador;

import com.gestion.proyectos.modelo.Categoria;
import com.gestion.proyectos.repositorio.CategoriaRepositorio;
import com.gestion.proyectos.repositorio.ClienteRepositorio;
import com.gestion.proyectos.repositorio.ProductoRepositorio;
import com.gestion.proyectos.servicio.PedidoServicio;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.lang.NonNull;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class HomeControlador {

    private final ProductoRepositorio  productoRepositorio;
    private final ClienteRepositorio   clienteRepositorio;
    private final CategoriaRepositorio categoriaRepositorio;
    private final PedidoServicio      pedidoServicio;

    private static final int PAGE_SIZE = 20;

    public HomeControlador(ProductoRepositorio productoRepositorio,
                           ClienteRepositorio clienteRepositorio,
                           CategoriaRepositorio categoriaRepositorio,
                           PedidoServicio pedidoServicio) {
        this.productoRepositorio  = productoRepositorio;
        this.clienteRepositorio   = clienteRepositorio;
        this.categoriaRepositorio = categoriaRepositorio;
        this.pedidoServicio      = pedidoServicio;
    }

    @GetMapping("/")
    public String home(@AuthenticationPrincipal UserDetails userDetails,
                       @RequestParam(defaultValue = "0")  int    page,
                       @RequestParam(defaultValue = "") @NonNull String q,
                       @RequestParam(defaultValue = "")   String cat,
                       Model model) {

        // Redirigir al panel correspondiente según rol
        if (userDetails != null) {
            boolean isAdmin    = userDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            boolean isVendedor = userDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_VENDEDOR"));
            boolean isDist     = userDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_DISTRIBUIDOR"));
            if (isAdmin)    return "redirect:/admin";
            if (isVendedor) return "redirect:/productos";
            if (isDist)     return "redirect:/distribuidor/panel";
        }

        Pageable pageable = PageRequest.of(page, PAGE_SIZE, Sort.by("nombre").ascending());

        boolean hayQ   = !q.isBlank();
        boolean hayCat = cat != null && !cat.isBlank();

        Page<?> paginaProductos;
        if (hayQ && hayCat) {
            paginaProductos = productoRepositorio.findByNombreContainingAndIdCategoria(q.trim(), cat, pageable);
        } else if (hayQ) {
            paginaProductos = productoRepositorio.findByNombreContaining(q.trim(), pageable);
        } else if (hayCat) {
            paginaProductos = productoRepositorio.findByIdCategoria(cat, pageable);
        } else {
            paginaProductos = productoRepositorio.findAll(pageable);
        }

        model.addAttribute("productos",    paginaProductos.getContent());
        model.addAttribute("paginaActual", paginaProductos.getNumber());
        model.addAttribute("totalPaginas", paginaProductos.getTotalPages());
        model.addAttribute("totalItems",   paginaProductos.getTotalElements());
        model.addAttribute("q",            q);
        model.addAttribute("cat",          cat);

        // Categorías activas para el filtro.
        // Si por algún problema de datos no hay activas, mostramos todas
        // para que el usuario no vea un selector vacío.
        List<Categoria> categorias = categoriaRepositorio.findByActivaTrue();
        if (categorias.isEmpty()) {
            categorias = categoriaRepositorio.findAll();
        }
        model.addAttribute("categorias", categorias);

        // Mapa id -> nombre para mostrar en las tarjetas de producto
        Map<String, String> nombreCategoria = categorias.stream()
                .collect(Collectors.toMap(Categoria::getId, Categoria::getNombre));
        // Incluir también inactivas por si algún producto las referencia
        categoriaRepositorio.findAll().forEach(c ->
                nombreCategoria.putIfAbsent(c.getId(), c.getNombre()));
        model.addAttribute("nombreCategoria", nombreCategoria);

        // Datos del cliente
        if (userDetails != null) {
            clienteRepositorio.findByCorreo(userDetails.getUsername()).ifPresent(cliente -> {
                model.addAttribute("clienteNombre", cliente.getNombre());
                model.addAttribute("clienteRol",    cliente.getRol());

                if ("USER".equals(cliente.getRol())) {
                    int itemsCarrito = pedidoServicio.contarItems(cliente.getCorreo());
                    model.addAttribute("itemsCarrito", itemsCarrito);
                }

                cliente.setUltimoAcceso(LocalDateTime.now());
                clienteRepositorio.save(cliente);
            });
        }

        return "home";
    }
}
