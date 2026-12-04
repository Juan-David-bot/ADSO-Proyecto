package com.petzone.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GuardarCategoriaDTO(

    @NotBlank(message = "El nombre es obligatorio")
    @Size(
        max = 80,
        message = "El nombre admite maximo 80 caracteres"
    )
    String nombre,

    @NotBlank(message = "La descripcion es obligatoria")
    @Size(
        max = 500,
        message = "La descripcion admite maximo 500 caracteres"
    )
    String descripcion

) {
}