package com.petzone.backend.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.petzone.backend.entities.Pedido;
import com.petzone.backend.enums.EstadoPedido;

@Repository
public interface PedidoRepository
        extends JpaRepository<Pedido, Integer> {

    List<Pedido> findAllByOrderByFechaPedidoDesc();

    List<Pedido>
        findByCliente_IdClienteOrderByFechaPedidoDesc(
            Integer idCliente
        );

    Optional<Pedido>
        findByIdPedidoAndCliente_IdCliente(

            Integer idPedido,

            Integer idCliente

        );

    Optional<Pedido> findByCodigo(String codigo);

    List<Pedido> findByEstadoOrderByFechaPedidoDesc(
        EstadoPedido estado
    );

    long countByEstado(EstadoPedido estado);

}