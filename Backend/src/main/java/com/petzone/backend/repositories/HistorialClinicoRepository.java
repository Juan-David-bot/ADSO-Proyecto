package com.petzone.backend.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.petzone.backend.entities.HistorialClinico;

@Repository
public interface HistorialClinicoRepository
        extends JpaRepository<HistorialClinico, Integer> {

    boolean existsByCita_IdCita(
        Integer idCita
    );

    Optional<HistorialClinico> findByCita_IdCita(
        Integer idCita
    );

    Optional<HistorialClinico>
        findByCita_IdCitaAndEmpleado_IdEmpleado(
            Integer idCita,
            Integer idEmpleado
        );

    List<HistorialClinico>
        findByEmpleado_IdEmpleadoOrderByFechaAtencionDesc(
            Integer idEmpleado
        );

    List<HistorialClinico>
        findByCita_Cliente_IdClienteAndCita_Mascota_Cliente_IdClienteOrderByFechaAtencionDesc(
            Integer idClienteCita,
            Integer idPropietario
        );

    List<HistorialClinico>
        findByCita_Mascota_IdMascotaAndCita_Cliente_IdClienteAndCita_Mascota_Cliente_IdClienteOrderByFechaAtencionDesc(
            Integer idMascota,
            Integer idClienteCita,
            Integer idPropietario
        );

}