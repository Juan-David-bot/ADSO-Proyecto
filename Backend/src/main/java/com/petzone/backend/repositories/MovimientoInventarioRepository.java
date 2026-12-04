package com.petzone.backend.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.petzone.backend.entities.MovimientoInventario;
import com.petzone.backend.enums.TipoMovimientoInventario;

@Repository
public interface MovimientoInventarioRepository
        extends JpaRepository<MovimientoInventario, Integer> {

    List<MovimientoInventario>
        findAllByOrderByFechaDescIdMovimientoDesc();

    List<MovimientoInventario>
        findByProducto_IdProductoOrderByFechaDesc(
            Integer idProducto
        );

    List<MovimientoInventario>
        findByTipoOrderByFechaDesc(
            TipoMovimientoInventario tipo
        );

    Optional<MovimientoInventario>
        findByCodigo(String codigo);

    boolean existsByIdPedidoAndProducto_IdProductoAndTipo(

        Integer idPedido,

        Integer idProducto,

        TipoMovimientoInventario tipo

    );

}