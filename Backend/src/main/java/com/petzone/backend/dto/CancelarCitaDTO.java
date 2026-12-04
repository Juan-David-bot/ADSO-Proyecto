package com.petzone.backend.dto;

import jakarta.validation.constraints.*;

public record CancelarCitaDTO(

    @NotBlank(message = "Debes indicar el motivo")
    @Size(max = 500)
    String motivo

) {
}