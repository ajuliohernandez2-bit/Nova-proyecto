package com.gestion.proyectos.controlador;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controlador dedicado para renderizar la página de error.
 * Recibe status y message como query params desde el redirect del GlobalExceptionHandler.
 */
@Controller
public class ErrorControlador {

    @GetMapping("/error-page")
    public String errorPage(
            @RequestParam(defaultValue = "500") int status,
            @RequestParam(defaultValue = "Ha ocurrido un problema inesperado.") String message,
            Model model) {

        model.addAttribute("status", status);
        model.addAttribute("message", message);

        // Título según código
        String titulo;
        switch (status) {
            case 400 -> titulo = "Solicitud inválida";
            case 403 -> titulo = "Acceso denegado";
            case 404 -> titulo = "Página no encontrada";
            default  -> titulo = "Error del servidor";
        }
        model.addAttribute("error", titulo);

        return "error";
    }
}
