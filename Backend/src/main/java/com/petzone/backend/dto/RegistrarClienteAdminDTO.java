package com.petzone.backend.dto;

import java.time.LocalDate;

import com.petzone.backend.enums.TipoDocumento;

import jakarta.validation.constraints.*;

public record RegistrarClienteAdminDTO(

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 80)
    String nombre,

    @NotBlank(message = "El apellido es obligatorio")
    @Size(max = 80)
    String apellido,

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Ingresa un correo valido")
    @Size(max = 150)
    String correo,

    @NotBlank(message = "La contrasena es obligatoria")
    @Size(min = 15, max = 128)
    String contrasena,

    @NotBlank(message = "El telefono es obligatorio")
    @Pattern(regexp = "^[0-9]{10}$")
    String telefono,

    @NotBlank(message = "La ciudad es obligatoria")
    @Size(max = 80)
    String ciudad,

    TipoDocumento tipoDocumento,

    @Pattern(regexp = "^[a-zA-Z0-9]{5,25}$")
    String numeroDocumento,

    @Past(message = "Fecha de nacimiento no valida")
    LocalDate fechaNacimiento

) {

    @AssertTrue(
        message = "Debes indicar el tipo y numero de documento"
    )
    public boolean isDocumentoValido() {

        return
            (tipoDocumento == null && numeroDocumento == null)
            ||
            (tipoDocumento != null
                && numeroDocumento != null
                && !numeroDocumento.isBlank());

    }

}