package com.petzone.backend.dto;

import com.petzone.backend.enums.EstadoPedido;

import jakarta.validation.constraints.*;

public record CambiarEstadoPedidoDTO(

    @NotNull(message = "Debes seleccionar un estado")
    EstadoPedido estado,

    @Size(max = 500)
    String observaciones

) {
}