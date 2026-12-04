package com.petzone.backend.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.petzone.backend.entities.Mascota;
import com.petzone.backend.enums.EstadoRegistro;

@Repository
public interface MascotaRepository
        extends JpaRepository<Mascota, Integer> {

    List<Mascota> findAllByOrderByNombreAsc();

    List<Mascota>
        findByCliente_IdClienteAndEstadoOrderByNombreAsc(
            Integer idCliente,
            EstadoRegistro estado
        );

    Optional<Mascota>
        findByIdMascotaAndCliente_IdClienteAndEstado(
            Integer idMascota,
            Integer idCliente,
            EstadoRegistro estado
        );

    List<Mascota> findByClienteIsNullAndEstado(
        EstadoRegistro estado
    );

    Optional<Mascota> findByImagen(String imagen);

    long countByEstado(EstadoRegistro estado);

}