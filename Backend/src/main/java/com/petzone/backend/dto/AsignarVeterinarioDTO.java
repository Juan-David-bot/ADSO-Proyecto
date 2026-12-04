package com.petzone.backend.dto;

import jakarta.validation.constraints.*;

public record AsignarVeterinarioDTO(

    @NotNull(message = "Debes seleccionar un veterinario")
    @Positive
    Integer idEmpleado

) {
}