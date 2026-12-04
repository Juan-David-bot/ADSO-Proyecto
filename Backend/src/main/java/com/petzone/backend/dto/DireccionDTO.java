package com.petzone.backend.dto;

public record DireccionDTO(

    Integer idDireccion,

    String alias,

    String destinatario,

    String telefono,

    String departamento,

    String ciudad,

    String barrio,

    String direccion,

    String complemento,

    boolean principal

) {
}