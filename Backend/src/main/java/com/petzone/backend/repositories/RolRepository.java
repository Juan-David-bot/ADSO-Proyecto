package com.petzone.backend.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.petzone.backend.entities.Rol;
import com.petzone.backend.enums.EstadoRegistro;

@Repository
public interface RolRepository
        extends JpaRepository<Rol, Integer> {

    Optional<Rol> findByNombre(String nombre);

    Optional<Rol> findByNombreAndEstado(
        String nombre,
        EstadoRegistro estado
    );

    boolean existsByNombre(String nombre);

    List<Rol> findByEstado(EstadoRegistro estado);

    List<Rol> findAllByOrderByNombreAsc();
}