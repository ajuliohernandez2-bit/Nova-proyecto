package com.gestion.proyectos.modelo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

/**
 * Cliente: entidad principal de autenticación y perfil.
 * Roles válidos: ADMIN | VENDEDOR | DISTRIBUIDOR | USER
 *
 * Los campos latitud/longitud permiten geolocalizar al distribuidor.
 * fotoReferenciaUrl almacena la URL de Cloudinary de su foto de referencia.
 * oauthProveedor indica si el usuario fue creado vía OAuth (google/github) o null si fue local.
 */
@Document(collection = "clientes")
public class Cliente {

    @Id
    private String id;
    private String nombre;

    @Indexed(unique = true)
    private String correo;

    private String password;
    private String telefono;
    private String direccion;

    /** Roles válidos: ADMIN | VENDEDOR | DISTRIBUIDOR | USER */
    private String rol = "USER";

    private LocalDateTime fechaRegistro;
    private LocalDateTime ultimoAcceso;
    private boolean bloqueado = false;

    // ── Campos para DISTRIBUIDOR ──────────────────────────────────────────
    /** Latitud de la ubicación del distribuidor (o cliente) */
    private Double latitud;
    /** Longitud de la ubicación del distribuidor (o cliente) */
    private Double longitud;
    /** URL de Cloudinary con la foto de referencia del punto de entrega */
    private String fotoReferenciaUrl;

    // ── OAuth ─────────────────────────────────────────────────────────────
    /** "google" | "github" | null si es usuario local */
    private String oauthProveedor;
    /** ID único que retorna el proveedor OAuth */
    private String oauthId;

    // ── Getters / Setters ─────────────────────────────────────────────────
    public String getId()                            { return id; }
    public void   setId(String id)                   { this.id = id; }
    public String getNombre()                        { return nombre; }
    public void   setNombre(String nombre)           { this.nombre = nombre; }
    public String getCorreo()                        { return correo; }
    public void   setCorreo(String correo)           { this.correo = correo; }
    public String getPassword()                      { return password; }
    public void   setPassword(String password)       { this.password = password; }
    public String getTelefono()                      { return telefono; }
    public void   setTelefono(String telefono)       { this.telefono = telefono; }
    public String getDireccion()                     { return direccion; }
    public void   setDireccion(String direccion)     { this.direccion = direccion; }
    public String getRol()                           { return rol; }
    public void   setRol(String rol)                 { this.rol = rol; }
    public LocalDateTime getFechaRegistro()          { return fechaRegistro; }
    public void   setFechaRegistro(LocalDateTime f)  { this.fechaRegistro = f; }
    public LocalDateTime getUltimoAcceso()           { return ultimoAcceso; }
    public void   setUltimoAcceso(LocalDateTime u)   { this.ultimoAcceso = u; }
    public boolean isBloqueado()                     { return bloqueado; }
    public void    setBloqueado(boolean bloqueado)   { this.bloqueado = bloqueado; }
    public Double  getLatitud()                      { return latitud; }
    public void    setLatitud(Double latitud)        { this.latitud = latitud; }
    public Double  getLongitud()                     { return longitud; }
    public void    setLongitud(Double longitud)      { this.longitud = longitud; }
    public String  getFotoReferenciaUrl()            { return fotoReferenciaUrl; }
    public void    setFotoReferenciaUrl(String u)    { this.fotoReferenciaUrl = u; }
    public String  getOauthProveedor()               { return oauthProveedor; }
    public void    setOauthProveedor(String p)       { this.oauthProveedor = p; }
    public String  getOauthId()                      { return oauthId; }
    public void    setOauthId(String o)              { this.oauthId = o; }
}
