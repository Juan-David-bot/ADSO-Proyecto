package com.petzone.backend.dto;

import com.petzone.backend.enums.EspecieProducto;

import jakarta.validation.constraints.*;

public record ActualizarProductoDTO(

    @NotNull
    @Positive
    Integer idCategoria,

    @NotBlank
    @Pattern(regexp = "^[a-zA-Z0-9_-]{1,30}$")
    String codigo,

    @NotBlank
    @Size(max = 120)
    String nombre,

    @NotBlank
    @Size(max = 80)
    String marca,

    @NotNull
    EspecieProducto especie,

    @NotBlank
    @Size(max = 1000)
    String descripcion,

    @NotNull
    @PositiveOrZero
    Integer stockMinimo

) {
}