package com.petzone.backend.dto;

import jakarta.validation.constraints.*;

import com.petzone.backend.enums.MetodoPago;

public record RegistrarPagoDTO(

    @NotNull(message = "Debes seleccionar un pedido")
    @Positive
    Integer idPedido,

    @NotNull(message = "Debes seleccionar un metodo de pago")
    MetodoPago metodo

) {
}