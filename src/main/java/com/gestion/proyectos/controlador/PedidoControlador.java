package com.gestion.proyectos.controlador;

import com.gestion.proyectos.modelo.*;
import com.gestion.proyectos.repositorio.*;
import com.gestion.proyectos.servicio.PedidoServicio;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.lang.NonNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/pedidos")
public class PedidoControlador {

    private final PedidoRepositorio   pedidoRepositorio;
    private final ProductoRepositorio productoRepositorio;
    @SuppressWarnings("unused")
    private final PedidoServicio      pedidoServicio;
    private final MongoTemplate       mongoTemplate;

    public PedidoControlador(PedidoRepositorio pedidoRepositorio,
                             ProductoRepositorio productoRepositorio,
                             PedidoServicio pedidoServicio,
                             MongoTemplate mongoTemplate) {
        this.pedidoRepositorio   = pedidoRepositorio;
        this.productoRepositorio = productoRepositorio;
        this.pedidoServicio      = pedidoServicio;
        this.mongoTemplate       = mongoTemplate;
    }

    // ── Mis pedidos (usuario) — excluye PENDIENTE ────────────────────────────
    @GetMapping
    public String listar(@AuthenticationPrincipal UserDetails user, Model model) {
        List<Pedido> misPedidos = pedidoRepositorio
            .findByIdClienteOrderByFechaDesc(user.getUsername())
            .stream()
            .filter(p -> !Pedido.PENDIENTE.equals(p.getEstado()))
            .toList();
        model.addAttribute("pedidos", misPedidos);
        return "pedidos";
    }

    // ── Pedidos PENDIENTES abandonados (Admin/Vendedor) ──────────────────────
    @PreAuthorize("hasAnyRole('ADMIN','VENDEDOR')")
    @GetMapping("/pendientes")
    public String pendientes(Model model) {
        model.addAttribute("pedidos",
            pedidoRepositorio.findByEstadoOrderByFechaDesc(Pedido.PENDIENTE));
        model.addAttribute("tituloPagina", "⏳ Pedidos Pendientes (Abandonados)");
        return "pedidos-admin";
    }

    // ── Todos los pedidos (Admin/Vendedor) ───────────────────────────────────
    @PreAuthorize("hasAnyRole('ADMIN','VENDEDOR')")
    @GetMapping("/todos")
    public String todos(Model model) {
        model.addAttribute("pedidos", pedidoRepositorio.findAll());
        model.addAttribute("tituloPagina", "📋 Todos los Pedidos");
        return "pedidos-admin";
    }

    // ── Confirmar pedido (PENDIENTE → CONFIRMADO) ────────────────────────────
    @SuppressWarnings("null")
    @PostMapping("/confirmar")
    public String confirmar(@AuthenticationPrincipal UserDetails user,
                            @RequestParam String metodoPago,
                            @RequestParam String direccionEnvio,
                            RedirectAttributes redir) {

        if (direccionEnvio == null || direccionEnvio.isBlank()) {
            redir.addFlashAttribute("error", "La dirección de envío es obligatoria.");
            return "redirect:/carrito";
        }

        // El carrito ES el pedido PENDIENTE
        Pedido pedido = pedidoRepositorio
            .findByIdClienteAndEstado(user.getUsername(), Pedido.PENDIENTE)
            .orElse(null);

        if (pedido == null || pedido.getLineas().isEmpty()) {
            redir.addFlashAttribute("error", "Tu carrito está vacío.");
            return "redirect:/carrito";
        }

        // Descontar stock con operación atómica
        List<LineaPedido> lineas      = new ArrayList<>();
        List<String>      revertirIds = new ArrayList<>();

        for (LineaPedido lc : pedido.getLineas()) {
            Producto prod = productoRepositorio.findById(lc.getIdProducto()).orElse(null);
            if (prod == null) continue;

            Query    q = new Query(
                Criteria.where("_id").is(prod.getId()).and("stock").gte(lc.getCantidad()));
            Update   u = new Update().inc("stock", -lc.getCantidad());
            Producto actualizado = mongoTemplate.findAndModify(q, u, Producto.class);

            if (actualizado == null) {
                // Rollback
                for (String idRev : revertirIds) {
                    int cant = pedido.getLineas().stream()
                        .filter(l -> l.getIdProducto().equals(idRev))
                        .mapToInt(LineaPedido::getCantidad).findFirst().orElse(0);
                    mongoTemplate.updateFirst(
                        new Query(Criteria.where("_id").is(idRev)),
                        new Update().inc("stock", cant), Producto.class);
                }
                redir.addFlashAttribute("error", "Sin stock suficiente para: " + prod.getNombre());
                return "redirect:/carrito";
            }
            revertirIds.add(prod.getId());

            LineaPedido lp = new LineaPedido();
            lp.setIdProducto(prod.getId());
            lp.setNombreProducto(prod.getNombre());
            lp.setCantidad(lc.getCantidad());
            lp.setPrecioUnitario(prod.getPrecio());
            lp.setImagenUrl(prod.getImagenUrl());
            lineas.add(lp);
        }

        BigDecimal total = lineas.stream()
            .map(lp -> lp.getPrecioUnitario().multiply(BigDecimal.valueOf(lp.getCantidad())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        Pago pago = new Pago();
        pago.setMetodo(metodoPago);
        pago.setFecha(LocalDateTime.now());
        pago.setMonto(total);

        Envio envio = new Envio();
        envio.setDireccion(direccionEnvio.trim());
        envio.setEstado("pendiente");
        envio.setFechaEstimada(LocalDateTime.now().plusDays(5));

        // Actualizar el mismo documento PENDIENTE a CONFIRMADO
        pedido.setEstado(Pedido.CONFIRMADO);
        pedido.setFecha(LocalDateTime.now());
        pedido.setTotal(total);
        pedido.setLineas(lineas);
        pedido.setPago(pago);
        pedido.setEnvio(envio);
        pedidoRepositorio.save(pedido);

        redir.addFlashAttribute("exito", "¡Pedido confirmado con éxito!");
        return "redirect:/pedidos";
    }

    // ── Cambiar estado (Admin/Vendedor) ──────────────────────────────────────
    @PreAuthorize("hasAnyRole('ADMIN','VENDEDOR')")
    @PostMapping("/estado/{id}")
    public String cambiarEstado(@PathVariable @NonNull String id,
                                @RequestParam String estado,
                                RedirectAttributes redir) {

        List<String> validos = List.of(
            Pedido.CONFIRMADO, Pedido.ENVIADO, Pedido.ENTREGADO, Pedido.CANCELADO);

        if (!validos.contains(estado)) {
            redir.addFlashAttribute("error", "Estado inválido.");
            return "redirect:/pedidos/todos";
        }
        pedidoRepositorio.findById(id).ifPresentOrElse(p -> {
            p.setEstado(estado);
            pedidoRepositorio.save(p);
            redir.addFlashAttribute("exito", "Estado actualizado a: " + estado);
        }, () -> redir.addFlashAttribute("error", "Pedido no encontrado."));

        return "redirect:/pedidos/todos";
    }

    // ── Cancelar pedido (usuario, solo CONFIRMADO) ───────────────────────────
    @PostMapping("/cancelar/{id}")
    public String cancelar(@PathVariable @NonNull String id,
                           @AuthenticationPrincipal UserDetails user,
                           RedirectAttributes redir) {

        Pedido pedido = pedidoRepositorio.findById(id).orElse(null);
        if (pedido == null || !pedido.getIdCliente().equals(user.getUsername())) {
            redir.addFlashAttribute("error", "Pedido no encontrado.");
            return "redirect:/pedidos";
        }
        if (!Pedido.CONFIRMADO.equals(pedido.getEstado())) {
            redir.addFlashAttribute("error", "Solo se pueden cancelar pedidos CONFIRMADOS.");
            return "redirect:/pedidos";
        }

        for (LineaPedido lp : pedido.getLineas()) {
            mongoTemplate.updateFirst(
                new Query(Criteria.where("_id").is(lp.getIdProducto())),
                new Update().inc("stock", lp.getCantidad()),
                Producto.class);
        }

        pedido.setEstado(Pedido.CANCELADO);
        pedidoRepositorio.save(pedido);

        redir.addFlashAttribute("exito", "Pedido cancelado. Stock restaurado.");
        return "redirect:/pedidos";
    }
}
