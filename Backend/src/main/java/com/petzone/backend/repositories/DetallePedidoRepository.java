package com.petzone.backend.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.petzone.backend.entities.DetallePedido;

@Repository
public interface DetallePedidoRepository
        extends JpaRepository<DetallePedido, Integer> {

    List<DetallePedido>
        findByPedido_IdPedidoOrderByIdDetalleAsc(
            Integer idPedido
        );

}