package com.petzone.backend.dto;

import jakarta.validation.constraints.*;

public record AgregarProductoCarritoDTO(

    @NotNull(message = "Debes seleccionar un producto")
    @Positive
    Integer idProducto,

    @NotNull(message = "La cantidad es obligatoria")
    @Positive(message = "La cantidad debe ser mayor que cero")
    Integer cantidad

) {
}