package com.gestion.proyectos.modelo;

import java.time.LocalDateTime;

/** Subdocumento 1:1 dentro de {@link Pedido}. */
public class Envio {

    private String direccion;
    private String estado;
    private LocalDateTime fechaEstimada;

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaEstimada() {
        return fechaEstimada;
    }

    public void setFechaEstimada(LocalDateTime fechaEstimada) {
        this.fechaEstimada = fechaEstimada;
    }
}
