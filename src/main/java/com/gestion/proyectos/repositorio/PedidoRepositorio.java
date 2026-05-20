package com.gestion.proyectos.repositorio;

import com.gestion.proyectos.modelo.Pedido;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface PedidoRepositorio extends MongoRepository<Pedido, String> {

    List<Pedido> findByIdClienteOrderByFechaDesc(String idCliente);

    List<Pedido> findByEstadoOrderByFechaDesc(String estado);

    // Pedido PENDIENTE activo de un cliente (máximo uno)
    Optional<Pedido> findByIdClienteAndEstado(String idCliente, String estado);
}
