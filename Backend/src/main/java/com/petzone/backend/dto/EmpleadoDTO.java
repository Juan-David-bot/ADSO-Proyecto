package com.petzone.backend.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.petzone.backend.enums.EstadoRegistro;
import com.petzone.backend.enums.TipoDocumentoEmpleado;

public record EmpleadoDTO(

    Integer idEmpleado,
    Integer idUsuario,

    TipoDocumentoEmpleado tipoDocumento,
    String numeroDocumento,

    String nombre,
    String apellido,
    LocalDate fechaNacimiento,

    String telefono,
    String correo,

    List<String> roles,

    String tarjetaProfesional,
    String especialidad,

    LocalDate fechaContratacion,
    LocalDateTime fechaRegistro,

    EstadoRegistro estado

) {
}