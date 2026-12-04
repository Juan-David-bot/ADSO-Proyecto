package com.petzone.backend.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.petzone.backend.entities.Categoria;
import com.petzone.backend.enums.EstadoRegistro;

@Repository
public interface CategoriaRepository
        extends JpaRepository<Categoria, Integer> {

    Optional<Categoria> findByNombreIgnoreCase(
        String nombre
    );

    boolean existsByNombreIgnoreCase(
        String nombre
    );

    List<Categoria> findAllByOrderByNombreAsc();

    List<Categoria> findByEstadoOrderByNombreAsc(
        EstadoRegistro estado
    );

    Optional<Categoria> findByIdCategoriaAndEstado(
        Integer idCategoria,
        EstadoRegistro estado
    );

}