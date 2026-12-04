package com.petzone.backend.dto;

import java.time.LocalDate;

import com.petzone.backend.enums.TipoDocumentoEmpleado;

import jakarta.validation.constraints.*;

public record ActualizarEmpleadoDTO(

    @NotNull
    TipoDocumentoEmpleado tipoDocumento,

    @NotBlank
    @Pattern(regexp = "^[a-zA-Z0-9]{5,25}$")
    String numeroDocumento,

    @NotBlank
    @Size(max = 80)
    String nombre,

    @NotBlank
    @Size(max = 80)
    String apellido,

    @NotNull
    @Past
    LocalDate fechaNacimiento,

    @NotBlank
    @Pattern(regexp = "^[0-9]{10}$")
    String telefono,

    @Size(max = 50)
    String tarjetaProfesional,

    @Size(max = 120)
    String especialidad,

    @PastOrPresent
    LocalDate fechaContratacion

) {
}