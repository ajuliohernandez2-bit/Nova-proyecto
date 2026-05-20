package com.gestion.proyectos.servicio;

import com.gestion.proyectos.modelo.Calificacion;
import com.gestion.proyectos.modelo.Cliente;
import com.gestion.proyectos.modelo.Producto;
import com.gestion.proyectos.repositorio.ClienteRepositorio;
import com.gestion.proyectos.repositorio.PedidoRepositorio;
import com.gestion.proyectos.repositorio.ProductoRepositorio;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

/**
 * Lógica de negocio para calificaciones de productos.
 *
 * Regla: un cliente solo puede calificar si tiene un pedido ENTREGADO
 * que contenga ese producto. Solo puede dejar UNA calificación por producto.
 */
@Service
public class CalificacionServicio {

    private final ProductoRepositorio productoRepositorio;
    private final PedidoRepositorio   pedidoRepositorio;
    private final ClienteRepositorio  clienteRepositorio;

    public CalificacionServicio(ProductoRepositorio productoRepositorio,
                                PedidoRepositorio pedidoRepositorio,
                                ClienteRepositorio clienteRepositorio) {
        this.productoRepositorio = productoRepositorio;
        this.pedidoRepositorio   = pedidoRepositorio;
        this.clienteRepositorio  = clienteRepositorio;
    }

    /**
     * @return "OK" si se guardó, mensaje de error si no.
     */
    public String calificar(@NonNull String idProducto, String correoCliente,
                            int estrellas, String comentario) {

        Producto producto = productoRepositorio.findById(idProducto).orElse(null);
        if (producto == null) return "Producto no encontrado";

        Cliente cliente = clienteRepositorio.findByCorreo(correoCliente).orElse(null);
        if (cliente == null) return "Cliente no encontrado";

        // Verificar que compró y recibió el producto
        boolean comproProd = pedidoRepositorio
                .findByIdClienteOrderByFechaDesc(cliente.getId())
                .stream()
                .filter(p -> "ENTREGADO".equalsIgnoreCase(p.getEstado()))
                .flatMap(p -> p.getLineas().stream())
                .anyMatch(l -> idProducto.equals(l.getIdProducto()));

        if (!comproProd) return "Solo puedes calificar productos que ya recibiste";

        // Verificar que no haya calificado ya
        boolean yaCalificó = producto.getCalificaciones().stream()
                .anyMatch(c -> correoCliente.equalsIgnoreCase(c.getCorreoCliente()));
        if (yaCalificó) return "Ya calificaste este producto";

        if (estrellas < 1 || estrellas > 5) return "Las estrellas deben ser entre 1 y 5";

        Calificacion cal = new Calificacion(correoCliente, cliente.getNombre(), estrellas, comentario);
        producto.getCalificaciones().add(cal);
        productoRepositorio.save(producto);
        return "OK";
    }
}
