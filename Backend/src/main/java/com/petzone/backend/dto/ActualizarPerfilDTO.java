package com.petzone.backend.dto;

import java.time.LocalDate;

import com.petzone.backend.enums.TipoDocumento;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.AssertTrue;

public record ActualizarPerfilDTO(

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 80)
    String nombre,

    @NotBlank(message = "El apellido es obligatorio")
    @Size(max = 80)
    String apellido,

    @NotBlank(message = "El telefono es obligatorio")
    @Pattern(
        regexp = "^[0-9]{10}$",
        message = "Ingresa un telefono de 10 digitos"
    )
    String telefono,

    @NotBlank(message = "La ciudad es obligatoria")
    @Size(max = 80)
    String ciudad,

    TipoDocumento tipoDocumento,

    @Pattern(
        regexp = "^[a-zA-Z0-9]{5,25}$",
        message = "Ingresa un documento valido"
    )
    String numeroDocumento,

    @Past(message = "La fecha de nacimiento no es valida")
    LocalDate fechaNacimiento

) {

    @AssertTrue(
        message = "Debes indicar el tipo y numero de documento"
    )
    public boolean isDocumentoValido() {

        return (tipoDocumento == null && numeroDocumento == null)
            || (tipoDocumento != null
                && numeroDocumento != null
                && !numeroDocumento.isBlank());

    }
}