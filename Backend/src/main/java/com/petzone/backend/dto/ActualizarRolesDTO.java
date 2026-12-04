package com.petzone.backend.dto;

import java.util.List;

import jakarta.validation.constraints.*;

public record ActualizarRolesDTO(

    @NotEmpty(message = "Debes seleccionar al menos un rol")
    @Size(max = 15)
    List<@NotBlank @Size(max = 40) String> roles

) {
}