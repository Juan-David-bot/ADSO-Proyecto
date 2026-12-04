package com.petzone.backend.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.petzone.backend.entities.Permiso;
import com.petzone.backend.enums.EstadoRegistro;

@Repository
public interface PermisoRepository
        extends JpaRepository<Permiso, Integer> {

    Optional<Permiso> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    List<Permiso> findByModulo(String modulo);

    List<Permiso> findByEstado(EstadoRegistro estado);

    List<Permiso> findByModuloAndEstado(
        String modulo,
        EstadoRegistro estado
    );

    List<Permiso> findAllByOrderByModuloAscNombreAsc();
}