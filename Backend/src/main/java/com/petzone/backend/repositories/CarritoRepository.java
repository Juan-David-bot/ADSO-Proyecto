package com.petzone.backend.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.petzone.backend.entities.Carrito;

@Repository
public interface CarritoRepository
        extends JpaRepository<Carrito, Integer> {

    Optional<Carrito> findByCliente_IdCliente(
        Integer idCliente
    );

}