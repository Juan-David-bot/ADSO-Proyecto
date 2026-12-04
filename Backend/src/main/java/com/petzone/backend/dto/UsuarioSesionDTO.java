package com.petzone.backend.dto;

import java.util.List;

public record UsuarioSesionDTO(

    Integer idUsuario,

    Integer idCliente,

    Integer idEmpleado,

    String nombre,

    String apellido,

    String correo,

    String telefono,

    boolean correoVerificado,

    List<String> roles,

    List<String> permisos

) {
}