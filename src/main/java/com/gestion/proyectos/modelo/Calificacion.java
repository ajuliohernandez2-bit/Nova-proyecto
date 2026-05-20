package com.gestion.proyectos.modelo;

import java.time.LocalDateTime;

/**
 * Subdocumento embebido dentro de Producto.
 * Representa la calificación (1-5 estrellas) que un cliente dejó
 * después de haber comprado el producto.
 */
public class Calificacion {

    /** Correo del cliente que calificó */
    private String correoCliente;
    /** Nombre visible del cliente */
    private String nombreCliente;
    /** Puntuación de 1 a 5 */
    private int estrellas;
    /** Comentario opcional */
    private String comentario;
    private LocalDateTime fecha;

    public Calificacion() {}

    public Calificacion(String correoCliente, String nombreCliente,
                        int estrellas, String comentario) {
        this.correoCliente = correoCliente;
        this.nombreCliente = nombreCliente;
        this.estrellas     = estrellas;
        this.comentario    = comentario;
        this.fecha         = LocalDateTime.now();
    }

    // ── Getters / Setters ─────────────────────────────────────────────────
    public String getCorreoCliente()              { return correoCliente; }
    public void   setCorreoCliente(String c)      { this.correoCliente = c; }
    public String getNombreCliente()              { return nombreCliente; }
    public void   setNombreCliente(String n)      { this.nombreCliente = n; }
    public int    getEstrellas()                  { return estrellas; }
    public void   setEstrellas(int e)             { this.estrellas = e; }
    public String getComentario()                 { return comentario; }
    public void   setComentario(String c)         { this.comentario = c; }
    public LocalDateTime getFecha()               { return fecha; }
    public void   setFecha(LocalDateTime f)       { this.fecha = f; }
}
