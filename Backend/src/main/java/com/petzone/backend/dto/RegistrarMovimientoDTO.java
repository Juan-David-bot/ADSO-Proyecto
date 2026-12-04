package com.petzone.backend.dto;

import jakarta.validation.constraints.*;

public record RegistrarMovimientoDTO(

    @NotNull(message = "Debes seleccionar un producto")
    @Positive
    Integer idProducto,

    @NotNull(message = "La cantidad es obligatoria")
    @Positive(message = "La cantidad debe ser mayor que cero")
    Integer cantidad,

    @NotBlank(message = "El motivo es obligatorio")
    @Size(max = 100)
    String motivo,

    @Size(max = 500)
    String observaciones

) {
}