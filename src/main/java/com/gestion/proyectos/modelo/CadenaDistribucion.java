package com.gestion.proyectos.modelo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * CadenaDistribucion vincula a un DISTRIBUIDOR con los clientes (compradores)
 * que están asignados a su zona geográfica.
 *
 * Un distribuidor tiene una sola CadenaDistribucion activa.
 * Los correos en "compradores" son los clientes que atiende.
 */
@Document(collection = "cadena_distribucion")
public class CadenaDistribucion {

    @Id
    private String id;

    /** Correo del cliente con rol DISTRIBUIDOR */
    private String correoDistribuidor;

    /** Nombre descriptivo de la zona (ej: "Zona Norte - Cartagena") */
    private String nombreZona;

    /** Lista de correos de compradores asignados a este distribuidor */
    private List<String> correosCompradores = new ArrayList<>();

    private LocalDateTime fechaCreacion;
    private boolean activo = true;

    // ── Getters / Setters ─────────────────────────────────────────────────
    public String getId()                                { return id; }
    public void   setId(String id)                       { this.id = id; }
    public String getCorreoDistribuidor()                { return correoDistribuidor; }
    public void   setCorreoDistribuidor(String c)        { this.correoDistribuidor = c; }
    public String getNombreZona()                        { return nombreZona; }
    public void   setNombreZona(String n)                { this.nombreZona = n; }
    public List<String> getCorreosCompradores()          { return correosCompradores; }
    public void   setCorreosCompradores(List<String> l)  { this.correosCompradores = l; }
    public LocalDateTime getFechaCreacion()              { return fechaCreacion; }
    public void   setFechaCreacion(LocalDateTime f)      { this.fechaCreacion = f; }
    public boolean isActivo()                            { return activo; }
    public void    setActivo(boolean activo)             { this.activo = activo; }
}
