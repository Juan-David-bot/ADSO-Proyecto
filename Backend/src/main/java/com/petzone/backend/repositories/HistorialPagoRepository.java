package com.petzone.backend.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.petzone.backend.entities.HistorialPago;

@Repository
public interface HistorialPagoRepository
        extends JpaRepository<HistorialPago, Integer> {

    List<HistorialPago>
        findByPago_IdPagoOrderByFechaAscIdHistorialAsc(
            Integer idPago
        );

}