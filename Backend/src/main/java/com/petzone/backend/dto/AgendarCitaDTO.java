package com.petzone.backend.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.*;

public record AgendarCitaDTO(

    @NotNull(message = "Debes seleccionar una mascota")
    @Positive
    Integer idMascota,

    @NotNull(message = "Debes seleccionar un servicio")
    @Positive
    Integer idServicio,

    @NotNull(message = "Debes seleccionar una fecha")
    @FutureOrPresent
    LocalDate fechaCita,

    @NotNull(message = "Debes seleccionar una hora")
    LocalTime horaCita,

    @NotBlank(message = "El telefono es obligatorio")
    @Pattern(regexp = "^[0-9]{10}$")
    String telefonoContacto,

    @NotBlank(message = "El motivo es obligatorio")
    @Size(max = 1000)
    String motivo,

    boolean notificarCorreo,

    boolean notificarWhatsapp

) {
}