package com.petzone.backend.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.petzone.backend.entities.Direccion;
import com.petzone.backend.enums.EstadoRegistro;

@Repository
public interface DireccionRepository
        extends JpaRepository<Direccion, Integer> {

    List<Direccion>
        findByCliente_IdClienteAndEstadoOrderByPrincipalDescIdDireccionAsc(
            Integer idCliente,
            EstadoRegistro estado
        );

    Optional<Direccion>
        findByIdDireccionAndCliente_IdClienteAndEstado(
            Integer idDireccion,
            Integer idCliente,
            EstadoRegistro estado
        );

    Optional<Direccion>
        findByCliente_IdClienteAndPrincipalTrueAndEstado(
            Integer idCliente,
            EstadoRegistro estado
        );

    boolean existsByCliente_IdClienteAndEstado(
        Integer idCliente,
        EstadoRegistro estado
    );

    long countByCliente_IdClienteAndEstado(
        Integer idCliente,
        EstadoRegistro estado
    );

}