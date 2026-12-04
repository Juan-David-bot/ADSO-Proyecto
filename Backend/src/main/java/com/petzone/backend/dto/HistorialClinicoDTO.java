package com.petzone.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.petzone.backend.enums.EspecieMascota;

public record HistorialClinicoDTO(

    Integer idHistorial,

    Integer idCita,

    String codigoCita,

    Integer idMascota,

    String mascota,

    EspecieMascota especie,

    String raza,

    Integer idEmpleado,

    String veterinario,

    String tarjetaProfesional,

    String servicio,

    BigDecimal peso,

    String valoracion,

    String diagnostico,

    String tratamiento,

    String recomendaciones,

    LocalDate proximoControl,

    LocalDateTime fechaAtencion

) {
}