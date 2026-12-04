package com.petzone.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.*;

public record RegistrarHistorialClinicoDTO(

    @NotNull(message = "Debes seleccionar una cita")
    @Positive
    Integer idCita,

    @NotNull(message = "El peso es obligatorio")
    @DecimalMin(
        value = "0.01",
        message = "El peso debe ser mayor que cero"
    )
    @Digits(integer = 4, fraction = 2)
    BigDecimal peso,

    @NotBlank(message = "La valoracion es obligatoria")
    @Size(max = 10000)
    String valoracion,

    @NotBlank(message = "El diagnostico es obligatorio")
    @Size(max = 10000)
    String diagnostico,

    @NotBlank(message = "El tratamiento es obligatorio")
    @Size(max = 10000)
    String tratamiento,

    @NotBlank(message = "Las recomendaciones son obligatorias")
    @Size(max = 10000)
    String recomendaciones,

    @Future(message = "El proximo control debe ser futuro")
    LocalDate proximoControl

) {
}