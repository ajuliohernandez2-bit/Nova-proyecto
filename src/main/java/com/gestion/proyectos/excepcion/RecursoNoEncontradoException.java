package com.gestion.proyectos.excepcion;

/**
 * Excepción de negocio: se lanza cuando un recurso (producto, pedido, etc.)
 * no existe en la base de datos. El GlobalExceptionHandler la convierte en 404.
 */
public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
