package com.gestion.proyectos.modelo;

import java.math.BigDecimal;

/** Subdocumento embebido en {@link Pedido}. */
public class LineaPedido {

    private String     idProducto;
    private String     nombreProducto;
    private int        cantidad;
    private BigDecimal precioUnitario;
    private String     imagenUrl;       // snapshot de imagen

    public String getIdProducto()               { return idProducto; }
    public void   setIdProducto(String v)       { this.idProducto = v; }

    public String getNombreProducto()           { return nombreProducto; }
    public void   setNombreProducto(String v)   { this.nombreProducto = v; }

    public int  getCantidad()                   { return cantidad; }
    public void setCantidad(int v)              { this.cantidad = v; }

    public BigDecimal getPrecioUnitario()           { return precioUnitario; }
    public void       setPrecioUnitario(BigDecimal v){ this.precioUnitario = v; }

    public String getImagenUrl()                { return imagenUrl; }
    public void   setImagenUrl(String v)        { this.imagenUrl = v; }

    public BigDecimal getSubtotal() {
        if (precioUnitario == null) return BigDecimal.ZERO;
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }
}
