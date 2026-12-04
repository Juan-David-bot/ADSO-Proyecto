package com.petzone.backend.dto;

public record RespuestaRegistroDTO(

    String mensaje,

    Integer idUsuario,

    Integer idCliente

) {
}