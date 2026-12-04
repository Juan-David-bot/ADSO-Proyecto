package com.petzone.backend.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.petzone.backend.enums.EstadoRegistro;
import com.petzone.backend.enums.TipoDocumento;

public record ClienteDTO(

    Integer idCliente,

    Integer idUsuario,

    String nombre,

    String apellido,

    String correo,

    String telefono,

    String ciudad,

    TipoDocumento tipoDocumento,

    String numeroDocumento,

    LocalDate fechaNacimiento,

    LocalDateTime fechaRegistro,

    EstadoRegistro estado,

    boolean correoVerificado

) {
}