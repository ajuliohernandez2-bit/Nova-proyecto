package com.gestion.proyectos.servicio;

import com.gestion.proyectos.modelo.Carrito;
import com.gestion.proyectos.modelo.LineaCarrito;
import com.gestion.proyectos.modelo.Producto;
import com.gestion.proyectos.repositorio.CarritoRepositorio;
import com.gestion.proyectos.repositorio.ProductoRepositorio;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Servicio de carrito de compras.
 *
 * Centraliza toda la lógica de negocio: agregar, reducir, eliminar líneas,
 * calcular total y vaciar el carrito. El controlador solo debe llamar a estos
 * métodos y redirigir; no debe contener lógica de dominio.
 */
@Service
public class CarritoServicio {

    private final CarritoRepositorio  carritoRepositorio;
    private final ProductoRepositorio productoRepositorio;

    public CarritoServicio(CarritoRepositorio carritoRepositorio,
                           ProductoRepositorio productoRepositorio) {
        this.carritoRepositorio  = carritoRepositorio;
        this.productoRepositorio = productoRepositorio;
    }

    // ── Obtener o crear ───────────────────────────────────────────────────────

    /**
     * Devuelve el carrito del cliente. Si no existe, crea uno vacío en memoria
     * (sin persistirlo todavía).
     */
    public Carrito obtenerOCrear(String idCliente) {
        return carritoRepositorio.findByIdCliente(idCliente).orElseGet(() -> {
            Carrito c = new Carrito();
            c.setIdCliente(idCliente);
            return c;
        });
    }

    // ── Agregar producto ─────────────────────────────────────────────────────

    /**
     * Agrega {@code cantidad} unidades de {@code idProducto} al carrito.
     *
     * Validaciones:
     * - El producto debe existir.
     * - La cantidad debe ser > 0.
     * - La cantidad total en el carrito no puede superar el stock disponible.
     *
     * @return mensaje de error, o null si todo fue bien.
     */
    public String agregar(String idCliente, @NonNull String idProducto, int cantidad) {

        if (cantidad <= 0) {
            return "La cantidad debe ser mayor que cero.";
        }

        Producto producto = productoRepositorio.findById(idProducto).orElse(null);
        if (producto == null) {
            return "Producto no encontrado.";
        }
        if (producto.getStock() <= 0) {
            return "El producto \"" + producto.getNombre() + "\" está sin stock.";
        }

        Carrito carrito = obtenerOCrear(idCliente);

        // ¿Ya está en el carrito?
        Optional<LineaCarrito> lineaExistente = carrito.getLineas().stream()
                .filter(l -> l.getIdProducto().equals(idProducto))
                .findFirst();

        if (lineaExistente.isPresent()) {
            LineaCarrito linea     = lineaExistente.get();
            int          nuevaCant = linea.getCantidad() + cantidad;
            if (nuevaCant > producto.getStock()) {
                return "Solo hay " + producto.getStock()
                        + " unidades disponibles de \"" + producto.getNombre() + "\". "
                        + "Ya tienes " + linea.getCantidad() + " en el carrito.";
            }
            linea.setCantidad(nuevaCant);
            // Actualizar snapshot de precio por si cambió
            linea.setPrecioUnitario(producto.getPrecio());
        } else {
            if (cantidad > producto.getStock()) {
                return "Solo hay " + producto.getStock()
                        + " unidades disponibles de \"" + producto.getNombre() + "\".";
            }
            LineaCarrito nueva = new LineaCarrito();
            nueva.setIdProducto(idProducto);
            nueva.setNombreProducto(producto.getNombre());   // snapshot
            nueva.setPrecioUnitario(producto.getPrecio());   // snapshot
            nueva.setImagenUrl(producto.getImagenUrl());     // snapshot
            nueva.setCantidad(cantidad);
            carrito.getLineas().add(nueva);
        }

        carritoRepositorio.save(carrito);
        return null; // sin error
    }

    // ── Actualizar cantidad ──────────────────────────────────────────────────

    /**
     * Establece la cantidad de una línea existente a {@code nuevaCantidad}.
     * Si {@code nuevaCantidad} <= 0, elimina la línea.
     *
     * @return mensaje de error, o null si todo fue bien.
     */
    public String actualizarCantidad(String idCliente, @NonNull String idProducto, int nuevaCantidad) {

        if (nuevaCantidad <= 0) {
            return eliminar(idCliente, idProducto);
        }

        Producto producto = productoRepositorio.findById(idProducto).orElse(null);
        if (producto == null) {
            return "Producto no encontrado.";
        }
        if (nuevaCantidad > producto.getStock()) {
            return "Solo hay " + producto.getStock()
                    + " unidades disponibles de \"" + producto.getNombre() + "\".";
        }

        carritoRepositorio.findByIdCliente(idCliente).ifPresent(carrito -> {
            carrito.getLineas().stream()
                    .filter(l -> l.getIdProducto().equals(idProducto))
                    .findFirst()
                    .ifPresent(l -> {
                        l.setCantidad(nuevaCantidad);
                        l.setPrecioUnitario(producto.getPrecio()); // refrescar precio
                    });
            carritoRepositorio.save(carrito);
        });

        return null;
    }

    // ── Eliminar línea ───────────────────────────────────────────────────────

    /**
     * Elimina la línea correspondiente a {@code idProducto} del carrito.
     *
     * @return mensaje de error, o null si todo fue bien.
     */
    public String eliminar(String idCliente, String idProducto) {
        carritoRepositorio.findByIdCliente(idCliente).ifPresent(carrito -> {
            carrito.getLineas().removeIf(l -> l.getIdProducto().equals(idProducto));
            carritoRepositorio.save(carrito);
        });
        return null;
    }

    // ── Vaciar ───────────────────────────────────────────────────────────────

    /** Elimina todas las líneas del carrito (se usa tras confirmar un pedido). */
    public void vaciar(String idCliente) {
        carritoRepositorio.findByIdCliente(idCliente).ifPresent(carrito -> {
            carrito.getLineas().clear();
            carritoRepositorio.save(carrito);
        });
    }

    // ── Calcular total ───────────────────────────────────────────────────────

    /**
     * Calcula el total del carrito usando los precios snapshot guardados
     * en cada {@link LineaCarrito}. No hace consultas extra a la BD.
     */
    public BigDecimal calcularTotal(Carrito carrito) {
        if (carrito == null || carrito.getLineas().isEmpty()) {
            return BigDecimal.ZERO;
        }
        return carrito.getLineas().stream()
                .map(l -> {
                    BigDecimal precio = l.getPrecioUnitario() != null
                            ? l.getPrecioUnitario() : BigDecimal.ZERO;
                    return precio.multiply(BigDecimal.valueOf(l.getCantidad()));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // ── Contar ítems ─────────────────────────────────────────────────────────

    /** Devuelve el número total de unidades en el carrito (suma de cantidades). */
    public int contarItems(String idCliente) {
        return carritoRepositorio.findByIdCliente(idCliente)
                .map(c -> c.getLineas().stream().mapToInt(LineaCarrito::getCantidad).sum())
                .orElse(0);
    }
}
