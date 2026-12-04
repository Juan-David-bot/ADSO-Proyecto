package com.petzone.backend.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.petzone.backend.enums.TipoDocumento;

public record PerfilClienteDTO(

    Integer idUsuario,

    Integer idCliente,

    String nombre,

    String apellido,

    String correo,

    String telefono,

    String ciudad,

    TipoDocumento tipoDocumento,

    String numeroDocumento,

    LocalDate fechaNacimiento,

    LocalDateTime fechaRegistro,

    boolean correoVerificado

) {
}