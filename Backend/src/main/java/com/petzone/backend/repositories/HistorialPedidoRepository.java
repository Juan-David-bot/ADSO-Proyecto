package com.petzone.backend.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.petzone.backend.entities.HistorialPedido;

@Repository
public interface HistorialPedidoRepository
        extends JpaRepository<HistorialPedido, Integer> {

    List<HistorialPedido>
        findByPedido_IdPedidoOrderByFechaAscIdHistorialAsc(
            Integer idPedido
        );

}