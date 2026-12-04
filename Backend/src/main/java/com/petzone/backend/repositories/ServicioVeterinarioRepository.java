package com.petzone.backend.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.petzone.backend.entities.ServicioVeterinario;
import com.petzone.backend.enums.EstadoRegistro;

@Repository
public interface ServicioVeterinarioRepository
        extends JpaRepository<ServicioVeterinario, Integer> {

    List<ServicioVeterinario> findAllByOrderByNombreAsc();

    List<ServicioVeterinario> findByEstadoOrderByNombreAsc(
        EstadoRegistro estado
    );

    Optional<ServicioVeterinario> findByNombreIgnoreCase(
        String nombre
    );

    Optional<ServicioVeterinario> findByIdServicioAndEstado(
        Integer idServicio,
        EstadoRegistro estado
    );

}