package com.petzone.backend.dto;

import jakarta.validation.constraints.Size;

public record ConfirmarPagoDTO(

    @Size(max = 150)
    String referencia,

    @Size(max = 500)
    String observaciones

) {
}