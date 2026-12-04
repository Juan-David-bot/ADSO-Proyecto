package com.petzone.backend.dto;

import java.time.LocalDate;
import java.util.List;

import com.petzone.backend.enums.TipoDocumentoEmpleado;

import jakarta.validation.constraints.*;

public record RegistrarEmpleadoDTO(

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

    @NotBlank
    @Email
    @Size(max = 150)
    String correo,

    @NotBlank
    @Size(min = 15, max = 128)
    String contrasena,

    @NotEmpty
    @Size(max = 15)
    List<@NotBlank @Size(max = 40) String> roles,

    @Size(max = 50)
    String tarjetaProfesional,

    @Size(max = 120)
    String especialidad,

    @PastOrPresent
    LocalDate fechaContratacion

) {
}