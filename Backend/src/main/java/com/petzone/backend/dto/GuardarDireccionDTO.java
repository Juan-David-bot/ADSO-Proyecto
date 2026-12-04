package com.petzone.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record GuardarDireccionDTO(

    @NotBlank(message = "El alias es obligatorio")
    @Size(max = 50)
    String alias,

    @NotBlank(message = "El destinatario es obligatorio")
    @Size(max = 160)
    String destinatario,

    @NotBlank(message = "El telefono es obligatorio")
    @Pattern(
        regexp = "^[0-9]{10}$",
        message = "Ingresa un telefono de 10 digitos"
    )
    String telefono,

    @NotBlank(message = "El departamento es obligatorio")
    @Size(max = 80)
    String departamento,

    @NotBlank(message = "La ciudad es obligatoria")
    @Size(max = 80)
    String ciudad,

    @Size(max = 100)
    String barrio,

    @NotBlank(message = "La direccion es obligatoria")
    @Size(max = 200)
    String direccion,

    @Size(max = 200)
    String complemento,

    boolean principal

) {
}