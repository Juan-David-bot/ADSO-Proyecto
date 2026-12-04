package com.petzone.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegistroClienteDTO(

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 80)
    String nombre,

    @NotBlank(message = "El apellido es obligatorio")
    @Size(max = 80)
    String apellido,

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no es valido")
    @Size(max = 150)
    String correo,

    @NotBlank(message = "La contrasena es obligatoria")
    @Size(
        min = 15,
        max = 128,
        message = "La contrasena debe tener entre 15 y 128 caracteres"
    )
    String contrasena,

    @NotBlank(message = "El telefono es obligatorio")
    @Pattern(
        regexp = "^[0-9]{10}$",
        message = "Ingresa un telefono de 10 digitos"
    )
    String telefono,

    @NotBlank(message = "La ciudad es obligatoria")
    @Size(max = 80)
    String ciudad

) {
}