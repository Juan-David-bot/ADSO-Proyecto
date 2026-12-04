package com.petzone.backend.dto;

import jakarta.validation.constraints.*;

public record ObservacionesPagoDTO(

    @NotBlank(message = "Debes indicar el motivo de la operacion")
    @Size(max = 500)
    String observaciones

) {
}