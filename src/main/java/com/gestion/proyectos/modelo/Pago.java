package com.gestion.proyectos.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Subdocumento 1:1 dentro de {@link Pedido}. */
public class Pago {

    private String metodo;
    private LocalDateTime fecha;
    private BigDecimal monto;

    public String getMetodo() {
        return metodo;
    }

    public void setMetodo(String metodo) {
        this.metodo = metodo;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }
}
