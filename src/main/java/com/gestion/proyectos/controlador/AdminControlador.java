package com.gestion.proyectos.controlador;

import com.gestion.proyectos.repositorio.CarritoRepositorio;
import com.gestion.proyectos.repositorio.CategoriaRepositorio;
import com.gestion.proyectos.repositorio.ClienteRepositorio;
import com.gestion.proyectos.repositorio.PedidoRepositorio;
import com.gestion.proyectos.repositorio.ProductoRepositorio;

import org.springframework.lang.NonNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminControlador {

    private final ClienteRepositorio   clienteRepositorio;
    private final ProductoRepositorio  productoRepositorio;
    private final PedidoRepositorio    pedidoRepositorio;
    private final CategoriaRepositorio categoriaRepositorio;
    private final CarritoRepositorio   carritoRepositorio;

    private static final java.util.List<String> ROLES_VALIDOS =
            java.util.List.of("ADMIN", "VENDEDOR", "DISTRIBUIDOR", "USER");

    public AdminControlador(ClienteRepositorio clienteRepositorio,
                             ProductoRepositorio productoRepositorio,
                             PedidoRepositorio pedidoRepositorio,
                             CategoriaRepositorio categoriaRepositorio,
                             CarritoRepositorio carritoRepositorio) {
        this.clienteRepositorio   = clienteRepositorio;
        this.productoRepositorio  = productoRepositorio;
        this.pedidoRepositorio    = pedidoRepositorio;
        this.categoriaRepositorio = categoriaRepositorio;
        this.carritoRepositorio   = carritoRepositorio;
    }

    // ── Dashboard ────────────────────────────────────────────────────────────

    @GetMapping
    public String dashboard(Model model) {
        // Métricas generales
        model.addAttribute("totalUsuarios",   clienteRepositorio.count());
        model.addAttribute("totalProductos",  productoRepositorio.count());
        model.addAttribute("totalPedidos",    pedidoRepositorio.count());
        model.addAttribute("totalCategorias", categoriaRepositorio.count());

        // Usuarios por rol
        model.addAttribute("totalAdmins",        clienteRepositorio.findByRol("ADMIN").size());
        model.addAttribute("totalVendedores",     clienteRepositorio.findByRol("VENDEDOR").size());
        model.addAttribute("totalDistribuidores", clienteRepositorio.findByRol("DISTRIBUIDOR").size());
        model.addAttribute("totalClientes",       clienteRepositorio.findByRol("USER").size());
        model.addAttribute("totalBloqueados",
                clienteRepositorio.findAll().stream().filter(c -> c.isBloqueado()).count());

        // Pedidos por estado
        long confirmados = pedidoRepositorio.findAll().stream()
                .filter(p -> "confirmado".equals(p.getEstado())).count();
        long enviados = pedidoRepositorio.findAll().stream()
                .filter(p -> "enviado".equals(p.getEstado())).count();
        long entregados = pedidoRepositorio.findAll().stream()
                .filter(p -> "entregado".equals(p.getEstado())).count();
        long cancelados = pedidoRepositorio.findAll().stream()
                .filter(p -> "cancelado".equals(p.getEstado())).count();
        model.addAttribute("pedidosConfirmados", confirmados);
        model.addAttribute("pedidosEnviados",    enviados);
        model.addAttribute("pedidosEntregados",  entregados);
        model.addAttribute("pedidosCancelados",  cancelados);

        // Ingresos totales (pedidos entregados)
        java.math.BigDecimal ingresos = pedidoRepositorio.findAll().stream()
                .filter(p -> "entregado".equals(p.getEstado()))
                .map(p -> p.getTotal() != null ? p.getTotal() : java.math.BigDecimal.ZERO)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        model.addAttribute("ingresosTotal", ingresos);

        // Productos sin stock
        long sinStock = productoRepositorio.findAll().stream()
                .filter(p -> p.getStock() == 0).count();
        model.addAttribute("productosSinStock", sinStock);

        // Últimos 5 pedidos
        model.addAttribute("ultimosPedidos", pedidoRepositorio.findAll().stream()
                .sorted((a, b) -> b.getFecha().compareTo(a.getFecha()))
                .limit(5)
                .toList());

        return "admin-dashboard";
    }

    // ── Usuarios ─────────────────────────────────────────────────────────────

    @GetMapping("/usuarios")
    public String listarUsuarios(Model model) {
        model.addAttribute("usuarios", clienteRepositorio.findAll());
        model.addAttribute("rolesValidos", ROLES_VALIDOS);
        return "admin-usuarios";
    }

    @PostMapping("/usuarios/{id}/rol")
    public String cambiarRol(@PathVariable @NonNull String id,
                              @RequestParam String rol,
                              @AuthenticationPrincipal UserDetails user,
                              RedirectAttributes redir) {

        if (!ROLES_VALIDOS.contains(rol)) {
            redir.addFlashAttribute("error", "Rol inválido: " + rol);
            return "redirect:/admin/usuarios";
        }

        clienteRepositorio.findById(id).ifPresentOrElse(cliente -> {
            if (cliente.getCorreo().equals(user.getUsername())) {
                redir.addFlashAttribute("error", "No puedes cambiar tu propio rol.");
                return;
            }
            cliente.setRol(rol);
            clienteRepositorio.save(cliente);
            redir.addFlashAttribute("exito",
                    "Rol de " + cliente.getNombre() + " cambiado a " + rol + ".");
        }, () -> redir.addFlashAttribute("error", "Usuario no encontrado."));

        return "redirect:/admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/bloqueo")
    public String toggleBloqueo(@PathVariable @NonNull String id,
                                 @AuthenticationPrincipal UserDetails user,
                                 RedirectAttributes redir) {

        clienteRepositorio.findById(id).ifPresentOrElse(cliente -> {
            if (cliente.getCorreo().equals(user.getUsername())) {
                redir.addFlashAttribute("error", "No puedes bloquearte a ti mismo.");
                return;
            }
            cliente.setBloqueado(!cliente.isBloqueado());
            clienteRepositorio.save(cliente);
            String estado = cliente.isBloqueado() ? "bloqueado" : "desbloqueado";
            redir.addFlashAttribute("exito", cliente.getNombre() + " fue " + estado + ".");
        }, () -> redir.addFlashAttribute("error", "Usuario no encontrado."));

        return "redirect:/admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/eliminar")
    public String eliminarUsuario(@PathVariable @NonNull String id,
                                   @AuthenticationPrincipal UserDetails user,
                                   RedirectAttributes redir) {

        clienteRepositorio.findById(id).ifPresentOrElse(cliente -> {
            if (cliente.getCorreo().equals(user.getUsername())) {
                redir.addFlashAttribute("error", "No puedes eliminarte a ti mismo.");
                return;
            }
            // Limpiar carrito del usuario al eliminarlo
            carritoRepositorio.findByIdCliente(cliente.getCorreo())
                    .ifPresent(carritoRepositorio::delete);
            clienteRepositorio.delete(cliente);
            redir.addFlashAttribute("exito", "Usuario " + cliente.getNombre() + " eliminado.");
        }, () -> redir.addFlashAttribute("error", "Usuario no encontrado."));

        return "redirect:/admin/usuarios";
    }
}
