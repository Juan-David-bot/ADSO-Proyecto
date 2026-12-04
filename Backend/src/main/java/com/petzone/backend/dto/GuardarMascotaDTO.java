package com.petzone.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.*;

import com.petzone.backend.enums.EspecieMascota;
import com.petzone.backend.enums.SexoMascota;

public record GuardarMascotaDTO(

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 80)
    String nombre,

    @NotNull(message = "Debes seleccionar una especie")
    EspecieMascota especie,

    @Size(max = 80)
    String raza,

    @NotNull(message = "Debes seleccionar el sexo")
    SexoMascota sexo,

    @PastOrPresent(message = "Fecha de nacimiento no valida")
    LocalDate fechaNacimiento,

    @Size(max = 80)
    String color,

    @DecimalMin(value = "0.01")
    @Digits(integer = 4, fraction = 2)
    BigDecimal peso,

    boolean esterilizado,

    @Size(max = 1000)
    String observaciones

) {
}