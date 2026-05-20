package com.gestion.proyectos.modelo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "productos")
public class Producto {

    @Id
    private String id;
    private String nombre;
    private String descripcion;
    private BigDecimal precio;
    private int stock;
    private String imagenUrl;
    /** Referencia al _id de {@link Categoria} */
    private String idCategoria;

    /**
     * Correo del vendedor propietario de este producto.
     * null si el producto fue creado por ADMIN.
     */
    private String idVendedor;

    /**
     * Lista embebida de calificaciones (máx. 1 por cliente).
     * Se guarda directamente en el documento MongoDB del producto.
     */
    private List<Calificacion> calificaciones = new ArrayList<>();

    // ── Getters / Setters ─────────────────────────────────────────────────
    public String getId()                              { return id; }
    public void   setId(String id)                     { this.id = id; }
    public String getNombre()                          { return nombre; }
    public void   setNombre(String nombre)             { this.nombre = nombre; }
    public String getDescripcion()                     { return descripcion; }
    public void   setDescripcion(String d)             { this.descripcion = d; }
    public BigDecimal getPrecio()                      { return precio; }
    public void   setPrecio(BigDecimal precio)         { this.precio = precio; }
    public int    getStock()                           { return stock; }
    public void   setStock(int stock)                  { this.stock = stock; }
    public String getImagenUrl()                       { return imagenUrl; }
    public void   setImagenUrl(String imagenUrl)       { this.imagenUrl = imagenUrl; }
    public String getIdCategoria()                     { return idCategoria; }
    public void   setIdCategoria(String c)             { this.idCategoria = c; }
    public String getIdVendedor()                      { return idVendedor; }
    public void   setIdVendedor(String v)              { this.idVendedor = v; }
    public List<Calificacion> getCalificaciones()      { return calificaciones; }
    public void setCalificaciones(List<Calificacion> l){ this.calificaciones = l; }

    /** Promedio de estrellas redondeado a 1 decimal. 0.0 si no hay calificaciones. */
    public double getPromedioEstrellas() {
        if (calificaciones == null || calificaciones.isEmpty()) return 0.0;
        return calificaciones.stream()
                .mapToInt(Calificacion::getEstrellas)
                .average()
                .orElse(0.0);
    }
}
