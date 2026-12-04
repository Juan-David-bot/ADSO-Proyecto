package com.petzone.backend.dto;

import java.math.BigDecimal;

import com.petzone.backend.enums.EspecieProducto;

import jakarta.validation.constraints.*;

public record RegistrarProductoDTO(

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
    @DecimalMin("0.01")
    @Digits(integer = 10, fraction = 2)
    BigDecimal precio,

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 10, fraction = 2)
    BigDecimal costo,

    @NotNull
    @PositiveOrZero
    Integer stockMinimo

) {
}