package com.petzone.backend.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.petzone.backend.entities.DetalleCarrito;

@Repository
public interface DetalleCarritoRepository
        extends JpaRepository<DetalleCarrito, Integer> {

    List<DetalleCarrito>
        findByCarrito_IdCarritoOrderByIdDetalleAsc(
            Integer idCarrito
        );

    Optional<DetalleCarrito>
        findByCarrito_IdCarritoAndProducto_IdProducto(

            Integer idCarrito,

            Integer idProducto

        );

    void deleteByCarrito_IdCarrito(
        Integer idCarrito
    );

}