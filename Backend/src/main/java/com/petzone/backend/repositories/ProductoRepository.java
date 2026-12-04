package com.petzone.backend.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.petzone.backend.entities.Producto;
import com.petzone.backend.enums.EstadoRegistro;

@Repository
public interface ProductoRepository
        extends JpaRepository<Producto, Integer> {

    Optional<Producto> findByCodigoIgnoreCase(
        String codigo
    );

    boolean existsByCodigoIgnoreCase(
        String codigo
    );

    List<Producto> findAllByOrderByNombreAsc();

    List<Producto> findByCategoria_IdCategoria(
        Integer idCategoria
    );

    @Query("""
        SELECT p FROM Producto p
        JOIN FETCH p.categoria c
        WHERE p.estado = :estado
        AND c.estado = :estado
        ORDER BY p.nombre ASC
    """)
    List<Producto> listarProductosPublicos(
        @Param("estado") EstadoRegistro estado
    );

    @Query("""
        SELECT p FROM Producto p
        JOIN FETCH p.categoria c
        WHERE p.idProducto = :id
        AND p.estado = :estado
        AND c.estado = :estado
    """)
    Optional<Producto> buscarProductoPublico(

        @Param("id") Integer id,

        @Param("estado") EstadoRegistro estado

    );

    @Query("""
        SELECT p FROM Producto p
        WHERE p.stock <= p.stockMinimo
        AND p.estado = :estado
        ORDER BY p.stock ASC
    """)
    List<Producto> listarStockBajo(
        @Param("estado") EstadoRegistro estado
    );

}