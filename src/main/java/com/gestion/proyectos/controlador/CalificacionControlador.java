package com.gestion.proyectos.controlador;

import com.gestion.proyectos.servicio.CalificacionServicio;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * API REST para calificaciones.
 * POST /api/calificaciones/{idProducto}
 * Body: { "estrellas": 4, "comentario": "Muy bueno" }
 */
@RestController
@RequestMapping("/api/calificaciones")
public class CalificacionControlador {

    private final CalificacionServicio calificacionServicio;

    public CalificacionControlador(CalificacionServicio calificacionServicio) {
        this.calificacionServicio = calificacionServicio;
    }

    @PostMapping("/{idProducto}")
    public ResponseEntity<Map<String, String>> calificar(
            @PathVariable @NonNull String idProducto,
            @RequestParam int estrellas,
            @RequestParam(required = false, defaultValue = "") String comentario,
            @AuthenticationPrincipal UserDetails userDetails) {

        String correo = userDetails.getUsername();
        String resultado = calificacionServicio.calificar(idProducto, correo, estrellas, comentario);

        if ("OK".equals(resultado)) {
            return ResponseEntity.ok(Map.of("mensaje", "Calificación guardada"));
        } else {
            return ResponseEntity.badRequest().body(Map.of("error", resultado));
        }
    }
}
