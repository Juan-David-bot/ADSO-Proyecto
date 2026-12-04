package com.petzone.backend.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.petzone.backend.entities.HistorialPropietario;

@Repository
public interface HistorialPropietarioRepository
        extends JpaRepository<HistorialPropietario, Integer> {

    List<HistorialPropietario>
        findByMascota_IdMascotaOrderByFechaInicioDesc(
            Integer idMascota
        );

    Optional<HistorialPropietario>
        findByMascota_IdMascotaAndFechaFinIsNull(
            Integer idMascota
        );

}