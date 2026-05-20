package com.gestion.proyectos.dto;

public class RegistroResponse {

    private String id;
    private String correo;
    private String nombre;
    private String mensaje;

    public RegistroResponse() {
    }

    public RegistroResponse(String id, String correo, String nombre, String mensaje) {
        this.id = id;
        this.correo = correo;
        this.nombre = nombre;
        this.mensaje = mensaje;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}
