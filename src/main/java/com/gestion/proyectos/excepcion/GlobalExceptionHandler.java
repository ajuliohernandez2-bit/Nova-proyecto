package com.gestion.proyectos.excepcion;

import com.gestion.proyectos.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Manejo centralizado de errores.
 * - Rutas /api/** → JSON
 * - Vistas MVC   → redirect a /error con parámetros en query string
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private boolean esApiRequest(HttpServletRequest req) {
        String uri    = req.getRequestURI();
        String accept = req.getHeader("Accept");
        return uri.startsWith("/api/")
                || (accept != null && accept.contains("application/json")
                    && !accept.contains("text/html"));
    }

    // ── Redirigir a la página de error con parámetros ─────────────────────
    private void redirectError(HttpServletResponse res, int status, String msg) {
        try {
            String url = "/error-page?status=" + status
                    + "&message=" + java.net.URLEncoder.encode(msg, "UTF-8");
            res.sendRedirect(url);
        } catch (IOException ignored) {}
    }

    // ── 400 Validaciones @Valid ───────────────────────────────────────────

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Object validacionFallida(MethodArgumentNotValidException ex,
                                    HttpServletRequest req, HttpServletResponse res) {
        Map<String, String> detalles = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        fe -> fe.getField(),
                        fe -> fe.getDefaultMessage() != null ? fe.getDefaultMessage() : "Valor inválido",
                        (a, b) -> a, HashMap::new));

        if (esApiRequest(req)) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Datos de entrada no válidos", detalles));
        }
        redirectError(res, 400, "Revisa los campos del formulario e intenta de nuevo.");
        return null;
    }

    // ── 404 Ruta / recurso no encontrado ─────────────────────────────────

    @ExceptionHandler({NoHandlerFoundException.class, NoResourceFoundException.class})
    public Object noEncontrado(Exception ex, HttpServletRequest req, HttpServletResponse res) {
        if (esApiRequest(req)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Ruta no encontrada: " + req.getRequestURI()));
        }
        redirectError(res, 404, "La página \"" + req.getRequestURI() + "\" no existe.");
        return null;
    }

    // ── 404 Recurso propio ────────────────────────────────────────────────

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public Object recursoNoEncontrado(RecursoNoEncontradoException ex,
                                      HttpServletRequest req, HttpServletResponse res) {
        if (esApiRequest(req)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(ex.getMessage()));
        }
        redirectError(res, 404, ex.getMessage());
        return null;
    }

    // ── 500 Error general ─────────────────────────────────────────────────

    @ExceptionHandler(Exception.class)
    public Object errorGeneral(Exception ex, HttpServletRequest req, HttpServletResponse res) {
        System.err.println("[ERROR] " + ex.getClass().getSimpleName()
                + " en " + req.getRequestURI() + ": " + ex.getMessage());
        ex.printStackTrace();

        if (esApiRequest(req)) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Error interno del servidor. Intenta más tarde."));
        }
        redirectError(res, 500, "Ha ocurrido un problema inesperado. Por favor intenta de nuevo.");
        return null;
    }
}
