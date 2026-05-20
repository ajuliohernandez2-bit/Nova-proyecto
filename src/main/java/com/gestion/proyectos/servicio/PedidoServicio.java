package com.gestion.proyectos.servicio;

import com.gestion.proyectos.modelo.LineaPedido;
import com.gestion.proyectos.modelo.Pedido;
import com.gestion.proyectos.modelo.Producto;
import com.gestion.proyectos.repositorio.PedidoRepositorio;
import com.gestion.proyectos.repositorio.ProductoRepositorio;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Optional;

/**
 * Lógica del carrito/pedido PENDIENTE.
 * Un pedido PENDIENTE ES el carrito — no existe colección "carritos".
 */
@Service
public class PedidoServicio {

    private final PedidoRepositorio   pedidoRepositorio;
    private final ProductoRepositorio productoRepositorio;

    public PedidoServicio(PedidoRepositorio pedidoRepositorio,
                          ProductoRepositorio productoRepositorio) {
        this.pedidoRepositorio   = pedidoRepositorio;
        this.productoRepositorio = productoRepositorio;
    }

    // ── Obtener o crear pedido PENDIENTE ─────────────────────────────────────
    public Pedido obtenerOCrear(String idCliente) {
        return pedidoRepositorio
            .findByIdClienteAndEstado(idCliente, Pedido.PENDIENTE)
            .orElseGet(() -> {
                Pedido p = new Pedido();
                p.setIdCliente(idCliente);
                p.setEstado(Pedido.PENDIENTE);
                p.setFecha(LocalDateTime.now());
                p.setTotal(BigDecimal.ZERO);
                p.setLineas(new ArrayList<>());
                return p;
            });
    }

    // ── Agregar producto ─────────────────────────────────────────────────────
    public String agregar(String idCliente, @NonNull String idProducto, int cantidad) {
        if (cantidad <= 0) return "La cantidad debe ser mayor que cero.";

        Producto producto = productoRepositorio.findById(idProducto).orElse(null);
        if (producto == null) return "Producto no encontrado.";
        if (producto.getStock() <= 0) return "El producto \"" + producto.getNombre() + "\" está sin stock.";

        Pedido pedido = obtenerOCrear(idCliente);

        Optional<LineaPedido> existente = pedido.getLineas().stream()
            .filter(l -> l.getIdProducto().equals(idProducto))
            .findFirst();

        if (existente.isPresent()) {
            LineaPedido linea = existente.get();
            int nuevaCant = linea.getCantidad() + cantidad;
            if (nuevaCant > producto.getStock()) {
                return "Solo hay " + producto.getStock()
                    + " unidades de \"" + producto.getNombre() + "\". "
                    + "Ya tienes " + linea.getCantidad() + " en el carrito.";
            }
            linea.setCantidad(nuevaCant);
            linea.setPrecioUnitario(producto.getPrecio());
            linea.setImagenUrl(producto.getImagenUrl());
        } else {
            if (cantidad > producto.getStock()) {
                return "Solo hay " + producto.getStock()
                    + " unidades de \"" + producto.getNombre() + "\".";
            }
            LineaPedido nueva = new LineaPedido();
            nueva.setIdProducto(idProducto);
            nueva.setNombreProducto(producto.getNombre());
            nueva.setPrecioUnitario(producto.getPrecio());
            nueva.setImagenUrl(producto.getImagenUrl());
            nueva.setCantidad(cantidad);
            pedido.getLineas().add(nueva);
        }

        recalcularTotal(pedido);
        pedido.setFecha(LocalDateTime.now());
        pedidoRepositorio.save(pedido);
        return null;
    }

    // ── Actualizar cantidad ──────────────────────────────────────────────────
    public String actualizarCantidad(String idCliente, @NonNull String idProducto, int nuevaCantidad) {
        if (nuevaCantidad <= 0) return eliminar(idCliente, idProducto);

        Producto producto = productoRepositorio.findById(idProducto).orElse(null);
        if (producto == null) return "Producto no encontrado.";
        if (nuevaCantidad > producto.getStock()) {
            return "Solo hay " + producto.getStock()
                + " unidades de \"" + producto.getNombre() + "\".";
        }

        pedidoRepositorio.findByIdClienteAndEstado(idCliente, Pedido.PENDIENTE)
            .ifPresent(pedido -> {
                pedido.getLineas().stream()
                    .filter(l -> l.getIdProducto().equals(idProducto))
                    .findFirst()
                    .ifPresent(l -> {
                        l.setCantidad(nuevaCantidad);
                        l.setPrecioUnitario(producto.getPrecio());
                    });
                recalcularTotal(pedido);
                pedidoRepositorio.save(pedido);
            });
        return null;
    }

    // ── Eliminar línea ───────────────────────────────────────────────────────
    public String eliminar(String idCliente, String idProducto) {
        pedidoRepositorio.findByIdClienteAndEstado(idCliente, Pedido.PENDIENTE)
            .ifPresent(pedido -> {
                pedido.getLineas().removeIf(l -> l.getIdProducto().equals(idProducto));
                recalcularTotal(pedido);
                pedidoRepositorio.save(pedido);
            });
        return null;
    }

    // ── Vaciar ───────────────────────────────────────────────────────────────
    public void vaciar(String idCliente) {
        pedidoRepositorio.findByIdClienteAndEstado(idCliente, Pedido.PENDIENTE)
            .ifPresent(pedido -> {
                pedido.getLineas().clear();
                pedido.setTotal(BigDecimal.ZERO);
                pedidoRepositorio.save(pedido);
            });
    }

    // ── Calcular total ───────────────────────────────────────────────────────
    public BigDecimal calcularTotal(Pedido pedido) {
        if (pedido == null || pedido.getLineas().isEmpty()) return BigDecimal.ZERO;
        return pedido.getLineas().stream()
            .map(l -> {
                BigDecimal p = l.getPrecioUnitario() != null ? l.getPrecioUnitario() : BigDecimal.ZERO;
                return p.multiply(BigDecimal.valueOf(l.getCantidad()));
            })
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // ── Contar ítems (para el badge del navbar) ──────────────────────────────
    public int contarItems(String idCliente) {
        return pedidoRepositorio.findByIdClienteAndEstado(idCliente, Pedido.PENDIENTE)
            .map(p -> p.getLineas().stream().mapToInt(LineaPedido::getCantidad).sum())
            .orElse(0);
    }

    // ── Privado ──────────────────────────────────────────────────────────────
    private void recalcularTotal(Pedido pedido) {
        pedido.setTotal(calcularTotal(pedido));
    }
}
