package com.gestion.proyectos.modelo;

import java.math.BigDecimal;

/**
 * Subdocumento embebido en {@link Carrito} (sin colección propia).
 *
 * Guarda snapshots de nombre, precio e imagen del producto en el momento
 * en que se agrega al carrito. Esto evita N+1 queries al renderizar la
 * vista y protege ante cambios de precio o eliminación del producto.
 */
public class LineaCarrito {

    private String idProducto;
    private int    cantidad;

    // ── Snapshots (guardados al agregar al carrito) ────────────────────────
    /** Nombre del producto en el momento de agregar al carrito. */
    private String     nombreProducto;
    /** Precio unitario en el momento de agregar al carrito. */
    private BigDecimal precioUnitario;
    /** URL de imagen en el momento de agregar al carrito. */
    private String     imagenUrl;

    // ── Getters / Setters ──────────────────────────────────────────────────

    public String getIdProducto() { return idProducto; }
    public void   setIdProducto(String idProducto) { this.idProducto = idProducto; }

    public int  getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public String getNombreProducto() { return nombreProducto; }
    public void   setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }

    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public void       setPrecioUnitario(BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; }

    public String getImagenUrl() { return imagenUrl; }
    public void   setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }

    // ── Helpers ───────────────────────────────────────────────────────────

    /** Subtotal de esta línea (precio × cantidad). */
    public BigDecimal getSubtotal() {
        if (precioUnitario == null) return BigDecimal.ZERO;
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }
}
