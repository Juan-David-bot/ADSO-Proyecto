package com.petzone.backend.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.*;

public record ActualizarCostoDTO(

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 10, fraction = 2)
    BigDecimal costo

) {
}