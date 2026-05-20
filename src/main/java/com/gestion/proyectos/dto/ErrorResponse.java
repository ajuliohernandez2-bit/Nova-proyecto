package com.gestion.proyectos.dto;

import java.util.Map;

public class ErrorResponse {

    private String error;
    private Map<String, String> detalles;

    public ErrorResponse() {
    }

    public ErrorResponse(String error) {
        this.error = error;
    }

    public ErrorResponse(String error, Map<String, String> detalles) {
        this.error = error;
        this.detalles = detalles;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public Map<String, String> getDetalles() {
        return detalles;
    }

    public void setDetalles(Map<String, String> detalles) {
        this.detalles = detalles;
    }
}
