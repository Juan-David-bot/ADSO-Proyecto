package com.petzone.backend.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.*;

import com.petzone.backend.enums.ModalidadServicio;

public record GuardarServicioVeterinarioDTO(

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 120)
    String nombre,

    @Size(max = 1000)
    String descripcion,

    @NotNull(message = "Debes seleccionar una modalidad")
    ModalidadServicio modalidad,

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin("0.00")
    @Digits(integer = 10, fraction = 2)
    BigDecimal precio,

    @NotNull(message = "La duracion es obligatoria")
    @Min(5)
    @Max(600)
    Integer duracionMinutos

) {
}