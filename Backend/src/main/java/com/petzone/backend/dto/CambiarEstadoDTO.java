package com.petzone.backend.dto;

import com.petzone.backend.enums.EstadoRegistro;

import jakarta.validation.constraints.NotNull;

public record CambiarEstadoDTO(

    @NotNull(message = "Debes indicar el estado")
    EstadoRegistro estado

) {
}