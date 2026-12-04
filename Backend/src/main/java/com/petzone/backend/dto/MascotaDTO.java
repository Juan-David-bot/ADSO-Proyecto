package com.petzone.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.petzone.backend.enums.*;

public record MascotaDTO(

    Integer idMascota,

    Integer idCliente,

    String propietario,

    String nombre,

    EspecieMascota especie,

    String raza,

    SexoMascota sexo,

    LocalDate fechaNacimiento,

    Integer edad,

    String color,

    BigDecimal peso,

    boolean esterilizado,

    String imagen,

    String observaciones,

    EstadoRegistro estado,

    LocalDateTime fechaRegistro

) {
}