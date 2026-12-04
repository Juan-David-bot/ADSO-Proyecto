package com.petzone.backend.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.petzone.backend.entities.CitaVeterinaria;
import com.petzone.backend.enums.EstadoCita;

@Repository
public interface CitaVeterinariaRepository
        extends JpaRepository<CitaVeterinaria, Integer> {

    List<CitaVeterinaria>
        findAllByOrderByFechaCitaDescHoraCitaDesc();

    List<CitaVeterinaria>
        findByCliente_IdClienteOrderByFechaCitaDescHoraCitaDesc(
            Integer idCliente
        );

    List<CitaVeterinaria>
        findByEmpleado_IdEmpleadoOrderByFechaCitaDescHoraCitaDesc(
            Integer idEmpleado
        );

    Optional<CitaVeterinaria>
        findByIdCitaAndCliente_IdCliente(
            Integer idCita,
            Integer idCliente
        );

    List<CitaVeterinaria>
        findByEmpleado_IdEmpleadoAndFechaCitaAndEstadoIn(
            Integer idEmpleado,
            LocalDate fechaCita,
            List<EstadoCita> estados
        );

    List<CitaVeterinaria>
        findByMascota_IdMascotaAndFechaCitaAndEstadoIn(
            Integer idMascota,
            LocalDate fechaCita,
            List<EstadoCita> estados
        );

    long countByEstado(EstadoCita estado);

}