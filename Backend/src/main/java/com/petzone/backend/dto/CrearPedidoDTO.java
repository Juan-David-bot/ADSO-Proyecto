package com.petzone.backend.dto;

import jakarta.validation.constraints.*;

public record CrearPedidoDTO(

    @NotNull(message = "Debes seleccionar una direccion")
    @Positive
    Integer idDireccion,

    @Size(max = 500)
    String observaciones

) {
}