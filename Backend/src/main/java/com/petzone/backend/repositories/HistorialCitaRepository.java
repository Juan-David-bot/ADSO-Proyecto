package com.petzone.backend.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.petzone.backend.entities.HistorialCita;

@Repository
public interface HistorialCitaRepository
        extends JpaRepository<HistorialCita, Integer> {

    List<HistorialCita>
        findByCita_IdCitaOrderByFechaAscIdHistorialAsc(
            Integer idCita
        );

}